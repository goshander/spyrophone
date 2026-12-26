#!/usr/bin/env python3
"""Open Butterfly at zero catches on emulator-5574, then run this smoke test."""

from pathlib import Path
import re
import subprocess
import sys
import time


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "out" / "butterfly-check"
WIDTH, HEIGHT = 240, 320
MEADOW_X, MEADOW_Y, MEADOW_SIZE = 8, 92, 224
CATCHES = 61
FOCUS = re.compile(r"\bmCurrentFocus=[^\n]*\blocal\.kids/(?:local\.kids)?\.More(?=[\s}])")


def adb(*args):
    return subprocess.check_output(["adb", "-s", "emulator-5574", *args], timeout=10)


def focused():
    windows = adb("shell", "dumpsys", "activity", "activities").decode(errors="replace")
    if not FOCUS.search(windows):
        raise RuntimeError("Expected local.kids/.More to have window focus on emulator-5574")


def rgb(source, png=None):
    return subprocess.check_output(
        ["magick", str(source), "-alpha", "off", "-depth", "8", "rgb:-"],
        input=png, timeout=10,
    )


def capture():
    png = adb("exec-out", "screencap", "-p")
    width = int.from_bytes(png[16:20], "big")
    height = int.from_bytes(png[20:24], "big")
    if width != WIDTH or height not in (HEIGHT, HEIGHT + 18):
        raise RuntimeError("Expected 240x320 game space with optional system navigation bar")
    if height > HEIGHT:
        png = subprocess.check_output(["magick", "png:-", "-crop", "240x320+0+0", "+repage", "png:-"],
                                      input=png, timeout=10)
    return png, rgb("png:-", png)


def header(frame):
    # the counter is centered between the back button and meadow
    return frame[WIDTH * 3 * 52:WIDTH * 3 * 90]


def meadow_sample():
    for y in range(MEADOW_Y + 18, MEADOW_Y + MEADOW_SIZE - 16, 2):
        for x in range(MEADOW_X + 10, MEADOW_X + MEADOW_SIZE - 10, 2):
            screen = (y * WIDTH + x) * 3
            asset = ((y - MEADOW_Y) * MEADOW_SIZE + x - MEADOW_X) * 3
            yield x, y, screen, asset


SAMPLES = tuple(meadow_sample())


def differences(frame, meadow):
    return [
        (x, y) for x, y, screen, asset in SAMPLES
        if sum(abs(frame[screen + k] - meadow[asset + k]) for k in range(3)) > 75
    ]


def flyer_centers(points):
    # drift particles are small, so group only pixels in large connected regions
    unvisited = set(points)
    large_regions = []
    while unvisited:
        pending = [unvisited.pop()]
        region = []
        while pending:
            x, y = pending.pop()
            region.append((x, y))
            for dx in (-2, 0, 2):
                for dy in (-2, 0, 2):
                    neighbor = (x + dx, y + dy)
                    if neighbor in unvisited:
                        unvisited.remove(neighbor)
                        pending.append(neighbor)
        if len(region) >= 24:
            large_regions.extend(region)
    if len(large_regions) < 70:
        return []

    pixels = sorted(large_regions)

    def center(clump):
        return tuple(sum(axis) // len(clump) for axis in zip(*clump))

    if pixels[-1][0] - pixels[0][0] <= 66:
        return [center(pixels)]

    # the two flight lanes have separated centers even at their closest approach
    for split in sorted(range(65, len(pixels) - 64),
                        key=lambda i: pixels[i][0] - pixels[i - 1][0], reverse=True):
        if pixels[split][0] - pixels[split - 1][0] < 4:
            break
        left, right = center(pixels[:split]), center(pixels[split:])
        if right[0] - left[0] >= 60:
            return [left, right]
    return []


def expected(catches):
    meadow = catches // 10 % 6
    flyers = 2 if catches >= 10 and 3 <= catches % 10 <= 6 else 1
    return meadow, flyers


def ready(meadows, catches):
    meadow, flyers = expected(catches)
    for _ in range(10):
        png, frame = capture()
        points = differences(frame, meadows[meadow])
        # most of the meadow must match the corresponding local asset
        centers = flyer_centers(points) if len(points) < len(SAMPLES) * .19 else []
        if len(centers) == flyers:
            return png, frame, centers
        (OUT / "unexpected.png").write_bytes(png)
        time.sleep(.10)
    raise RuntimeError(f"At {catches} catches, expected meadow {meadow} with {flyers} flyer(s)")


def run():
    OUT.mkdir(parents=True, exist_ok=True)
    names = ["meadow", *[f"meadow{i}" for i in range(1, 6)]]
    meadows = [rgb(ROOT / "res" / "drawable-nodpi" / f"{name}.png") for name in names]
    if any(len(meadow) != MEADOW_SIZE ** 2 * 3 for meadow in meadows):
        raise RuntimeError("Expected all six source meadows to be 224x224")
    focused()

    for catches in range(int(sys.argv[1]) if len(sys.argv) > 1 else 0, CATCHES):
        meadow, flyers = expected(catches)
        for attempt in range(1, 7):
            png, frame, centers = ready(meadows, catches)
            x, y = centers[catches % flyers]
            focused()
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(.65)
            settled, result = capture()
            if header(result) != header(frame):
                break
        else:
            (OUT / f"miss-{catches:02}.png").write_bytes(settled)
            raise RuntimeError(f"No counter change after six taps at {catches} catches")

        (OUT / f"{catches:02}-meadow{meadow}-{flyers}flyers.png").write_bytes(png)
        (OUT / f"{catches + 1:02}-after-catch.png").write_bytes(settled)
        print(f"Catch {catches + 1:02}: meadow {meadow}, {flyers} flyer(s), "
              f"tap ({x}, {y}), attempt {attempt}", flush=True)

    final, _, _ = ready(meadows, CATCHES)
    (OUT / "61-meadow0-next.png").write_bytes(final)
    print(f"Verified 61 catches, six meadows, and the return to meadow 0. Evidence: {OUT}")


if __name__ == "__main__":
    try:
        run()
    except (OSError, RuntimeError, subprocess.SubprocessError) as error:
        sys.exit(f"Butterfly emulator check failed: {error}\nEvidence: {OUT}")
