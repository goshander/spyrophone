#!/usr/bin/env python3
"""Verify puzzle progression on a Galaxy Y running the separate QA build."""

import argparse
from pathlib import Path
import re
import socket
import struct
import subprocess
import sys
import tempfile
import time
import zlib


WIDTH, HEIGHT = 240, 320
LEFT, TOP, SIZE = 19, 78, 202
INSET = 9
PREVIEW = (211, 59)
NEXT = (120, 298)
CENTER = (120, 179)
PACKAGE = "local.kids.check"



def adb(serial, *args, timeout=15):
    return subprocess.run(
        ("adb", "-s", serial, *args), check=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        text=True, timeout=timeout,
    ).stdout


def check_focus(serial, screen="Puzzle"):
    if screen not in {"Home", "Play", "More", "Bonus", "Rail", "Puzzle", "ColorBook", "Flight", "Instruments"}:
        raise RuntimeError("Unknown QA screen")
    component = f"{PACKAGE}/local.kids.{screen}"
    activities = adb(serial, "shell", "dumpsys", "activity")
    windows = adb(serial, "shell", "dumpsys", "window", "windows")
    resumed = re.search(r"^[ \t]*mResumedActivity\s*[:=].*$", activities, re.MULTILINE)
    focused = re.search(r"^[ \t]*mFocusedApp\s*=.*$", windows, re.MULTILINE)
    current = re.search(r"mCurrentFocus=Window\{(\w+) paused=false}", windows)
    blocks = re.split(r"(?m)^[ \t]*Window #\d+ Window\{", windows)
    top = next((block for block in blocks[1:] if current and block.startswith(current[1] + " ")), "")
    if (not all(record and component + "}" in record[0] for record in (resumed, focused))
            or f"mSurface=Surface(name={component}," not in top):
        raise RuntimeError(f"Open {component} first. The QA screen must have input focus")


def tap(serial, points, screen="Puzzle"):
    for start in range(0, len(points), 4):
        send_batch(serial, points[start:start+4], screen)


def send_batch(serial, points, screen):
    check_focus(serial, screen)
    remote = "/data/local/tmp/spyro-puzzle-device.txt"
    lines = ["type= raw events", f"count= {2 * len(points)}", "speed= 1.0", "start data >>"]
    for index, (x, y) in enumerate(points):
        start = 1000 + index * 190
        lines.append(f"DispatchPointer({start},{start},0,{x},{y},1,1,0,1,1,0,0)")
        lines.append(f"DispatchPointer({start},{start + 70},1,{x},{y},1,1,0,1,1,0,0)")
    with tempfile.NamedTemporaryFile(mode="w", suffix=".txt") as script:
        script.write("\n".join(lines) + "\n")
        script.flush()
        adb(serial, "push", script.name, remote)
    check_focus(serial, screen)
    output = adb(serial, "shell", "monkey", "-v", "-p", PACKAGE, "-f", remote, "1",
                 timeout=max(15, 5 + len(points)))
    if not re.search(r"Events injected:\s*[1-9]\d*", output) or "aborted" in output.lower():
        raise RuntimeError(f"Touch input failed:\n{output}")
    time.sleep(0.35)


def framebuffer(serial):
    with socket.create_connection(("127.0.0.1", 5037), timeout=10) as connection:
        with connection.makefile("rb") as stream:
            for request in (f"host:transport:{serial}", "framebuffer:"):
                payload = request.encode("ascii")
                connection.sendall(f"{len(payload):04x}".encode("ascii") + payload)
                if stream.read(4) != b"OKAY":
                    raise RuntimeError(f"ADB rejected {request}")
            if stream.read(4) != struct.pack("<I", 1):
                raise RuntimeError("Expected the Galaxy Y legacy framebuffer")
            bits, length, width, height, ro, rl, bo, bl, go, gl, _, _ = struct.unpack(
                "<12I", stream.read(48)
            )
            if (width, height) != (WIDTH, HEIGHT) or bits not in (16, 32):
                raise RuntimeError(f"Expected 240x320 framebuffer, got {width}x{height} at {bits} bits")
            data = stream.read(length)
            if len(data) != WIDTH * HEIGHT * (bits // 8):
                raise RuntimeError("Unexpected framebuffer byte count")
    rgb = bytearray()
    for (value,) in struct.iter_unpack("<H" if bits == 16 else "<I", data):
        for offset, size in ((ro, rl), (go, gl), (bo, bl)):
            mask = (1 << size) - 1
            rgb.append(((value >> offset) & mask) * 255 // mask)
    return bytes(rgb)


def save_png(path, rgb):
    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))

    stride = WIDTH * 3
    rows = b"".join(b"\0" + rgb[offset:offset + stride] for offset in range(0, len(rgb), stride))
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">2I5B", WIDTH, HEIGHT, 8, 2, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b""))


def pixel(rgb, x, y):
    offset = 3 * (y * WIDTH + x)
    return rgb[offset:offset + 3]


def bounds(side):
    edges = [0]
    for remaining in range(side, 0, -1):
        edges.append(edges[-1] + (SIZE - edges[-1]) // remaining)
    return edges


def cells(side):
    edges = bounds(side)
    return [
        (LEFT + edges[column], TOP + edges[row], LEFT + edges[column + 1], TOP + edges[row + 1])
        for row in range(side) for column in range(side)
    ]


def sample_patch(rgb, box):
    left, top, right, bottom = box
    fractions = tuple((index + 2.5) / 15 for index in range(11))
    colors = bytearray()
    for row in fractions:
        for column in fractions:
            x = left + column * (right - left) - 0.5
            y = top + row * (bottom - top) - 0.5
            ix, iy = int(x), int(y)
            fx, fy = x - ix, y - iy
            for a, b, c, d in zip(pixel(rgb, ix, iy), pixel(rgb, ix + 1, iy),
                                  pixel(rgb, ix, iy + 1), pixel(rgb, ix + 1, iy + 1)):
                colors.append(round((a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy))
    return colors


def color_error(first, second):
    return sum(abs(a - b) for a, b in zip(first, second)) / len(first)


def backdrop(rgb, x, y):
    # compare the same phase of the phone's ordered color dithering
    ref = pixel(rgb, x % 4, HEIGHT // 2 + y % 4)
    return max(abs(a - b) for a, b in zip(pixel(rgb, x, y), ref)) <= 8


def grid_score(rgb, side):
    positions = range(7, SIZE - 7, 5)
    lines = []
    for edge in bounds(side)[1:-1]:
        lines.append(sum(backdrop(rgb, LEFT + edge, TOP + y) for y in positions))
        lines.append(sum(backdrop(rgb, LEFT + x, TOP + edge) for x in positions))
    return min(lines) / len(positions)


def check_grid(rgb, side):
    observed = [candidate for candidate in range(2, 6) if grid_score(rgb, candidate) >= 0.8]
    if not observed or max(observed) != side:
        actual = f"{max(observed)}x{max(observed)}" if observed else "no grid"
        raise RuntimeError(f"Expected a {side}x{side} grid, found {actual}")


def order_from_images(grid, hint, side):
    pad = 1 if side >= 4 else 2
    pieces = [sample_patch(grid, (left + pad, top + pad, right - pad, bottom - pad))
              for left, top, right, bottom in cells(side)]
    targets = [
        sample_patch(hint, (LEFT + INSET + column * (SIZE - 2 * INSET) / side,
                            TOP + INSET + row * (SIZE - 2 * INSET) / side,
                            LEFT + INSET + (column + 1) * (SIZE - 2 * INSET) / side,
                            TOP + INSET + (row + 1) * (SIZE - 2 * INSET) / side))
        for row in range(side) for column in range(side)
    ]
    order = []
    for index, piece in enumerate(pieces):
        ranked = sorted((color_error(piece, target), slot) for slot, target in enumerate(targets))
        best, slot = ranked[0]
        if best > 35 or ranked[1][0] - best < 1:
            raise RuntimeError(f"Ambiguous match at cell {index + 1}: {ranked[:2]}")
        order.append(slot)
    if sorted(order) != list(range(side * side)):
        raise RuntimeError(f"Tile matches are not a permutation: {order}")
    return order


def solve_taps(order, boxes):
    def center(index):
        left, top, right, bottom = boxes[index]
        return (left + right) // 2, (top + bottom) // 2

    points = []
    for index, piece in enumerate(order):
        if piece != index:
            source = order.index(index)
            points.extend((center(index), center(source)))
            order[index], order[source] = order[source], order[index]
    return points


def check_solved(solved, hint):
    def region(rgb):
        stride = 3 * WIDTH
        return b"".join(rgb[y * stride + LEFT * 3:y * stride + (LEFT + SIZE) * 3]
                        for y in range(TOP, TOP + SIZE))

    if region(solved) != region(hint):
        raise RuntimeError("The solved board does not display the full hint picture")
    for x, dx in ((LEFT + INSET, 1), (LEFT + SIZE - INSET - 1, -1)):
        for y, dy in ((TOP + INSET, 1), (TOP + SIZE - INSET - 1, -1)):
            if not backdrop(solved, x - dx, TOP + SIZE // 2) or not backdrop(solved, LEFT + SIZE // 2, y - dy):
                raise RuntimeError("The completed picture has lost its margin")
            if not backdrop(solved, x, y):
                raise RuntimeError(f"The solved picture has an unclipped corner at {(x, y)}")
            if backdrop(solved, x + dx * 5, y + dy * 5):
                raise RuntimeError(f"The solved picture does not reach corner {(x, y)}")


def run(serial, out):
    out.mkdir(parents=True, exist_ok=True)
    check_focus(serial)
    previous = None
    for stage, side in enumerate((2, 3, 4, 5, 5), 1):
        prefix = f"{stage}-{side}x{side}"
        grid = framebuffer(serial)
        save_png(out / f"{prefix}-grid.png", grid)
        check_grid(grid, side)
        tap(serial, [PREVIEW])
        hint = framebuffer(serial)
        save_png(out / f"{prefix}-hint.png", hint)
        if previous is not None and color_error(hint, previous) < 1:
            raise RuntimeError("The next puzzle repeated the previous picture")
        points = solve_taps(order_from_images(grid, hint, side), cells(side))
        if not points:
            raise RuntimeError("The board started solved")
        tap(serial, [CENTER])
        reopened = framebuffer(serial)
        check_grid(reopened, side)
        tap(serial, points)
        solved = framebuffer(serial)
        save_png(out / f"{prefix}-solved.png", solved)
        check_solved(solved, hint)
        previous = hint
        print(f"{prefix} solved with rounded corners ({len(points) // 2} swaps)", flush=True)
        if stage < 5:
            tap(serial, [NEXT])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True, help="exact serial of the attached Galaxy Y")
    args = parser.parse_args()
    if not re.fullmatch(r"[a-zA-Z0-9._:-]+", args.serial):
        parser.error("invalid ADB serial")
    output = Path(__file__).resolve().parents[1] / "out" / "puzzle-device"
    try:
        run(args.serial, output)
    except (OSError, RuntimeError, subprocess.SubprocessError, struct.error) as error:
        print(f"Puzzle device check failed: {error}\nScreenshots: {output}", file=sys.stderr)
        return 1
    print(f"Screenshots: {output}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
