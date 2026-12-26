#!/usr/bin/env python3
"""Verify picture matching on the Galaxy Y in local.kids.check/Play."""

import argparse
from itertools import combinations
from pathlib import Path
import re
import runpy
import struct
import subprocess
import sys
import time


HELPERS = runpy.run_path(str(Path(__file__).with_name("puzzle-device.py")))
WIDTH, HEIGHT = HELPERS["WIDTH"], HELPERS["HEIGHT"]
framebuffer = HELPERS["framebuffer"]
pixel = HELPERS["pixel"]
save_png = HELPERS["save_png"]
sample_patch = HELPERS["sample_patch"]
color_error = HELPERS["color_error"]
backdrop = HELPERS["backdrop"]
LEFT, TOP, RIGHT, BOTTOM = 8, 88, 232, 316
ADVANCED_HINT = (211, 68)


def edges(start, end, count):
    positions = [start]
    for remaining in range(count, 0, -1):
        positions.append(positions[-1] + (end - positions[-1]) // remaining)
    return positions


def boxes(side):
    columns = edges(LEFT, RIGHT, side)
    rows = edges(TOP, BOTTOM, side)
    return [(columns[x], rows[y], columns[x + 1], rows[y + 1])
            for y in range(side) for x in range(side)]


def center(box):
    left, top, right, bottom = box
    return (left + right) // 2, (top + bottom) // 2


def hue_is_gold(rgb, x, y):
    red, green, blue = pixel(rgb, x, y)
    return red >= 222 and 153 <= green <= 222 and 28 <= blue <= 111 and red - green >= 21


def hint_geometry(side):
    if side == 3:
        return center(boxes(side)[4]), 19
    return ADVANCED_HINT, 14


def has_hint(rgb, side):
    (x, y), radius = hint_geometry(side)
    gold = sum(hue_is_gold(rgb, xx, yy)
               for yy in range(y - radius, y + radius + 1)
               for xx in range(x - radius, x + radius + 1))
    return gold >= (28 if side == 3 else 14)


def grid_matches(rgb, side):
    cuts = [
        [(x + delta, y) for y in range(TOP + 8, BOTTOM - 8, 5)]
        for x in edges(LEFT, RIGHT, side)[1:-1] for delta in (-1, 0, 1)
    ]
    cuts.extend(
        [(x, y + delta) for x in range(LEFT + 8, RIGHT - 8, 5)]
        for y in edges(TOP, BOTTOM, side)[1:-1] for delta in (-1, 0, 1)
    )
    scores = [sum(backdrop(rgb, x, y) for x, y in line) / len(line) for line in cuts]
    if any(max(scores[i:i + 3]) < .79 for i in range(0, len(scores), 3)):
        return False

    for left, top, right, bottom in boxes(side):
        x, y = center((left, top, right, bottom))
        if all(backdrop(rgb, x + dx, y + dy) for dx in (-9, 0, 9) for dy in (-9, 0, 9)):
            return False
    return True


def check_board(rgb, side):
    if not grid_matches(rgb, side) or not has_hint(rgb, side):
        raise RuntimeError(f"Expected Pairs with a {side}x{side} grid and its hint star")


def focused_frame(serial):
    HELPERS["check_focus"](serial, "Play")
    return framebuffer(serial)


def tap_board(serial, side, points):
    check_board(focused_frame(serial), side)
    # the shared wrapper rechecks the exact QA activity immediately before injecting
    HELPERS["tap"](serial, points, "Play")


def card_art(rgb, box, dx=0, dy=0):
    left, top, right, bottom = box
    return sample_patch(rgb, (left + 6 + dx, top + 6 + dy, right - 6 + dx, bottom - 6 + dy))


def match_pairs(rgb, side):
    cells = boxes(side)
    playable = [index for index in range(len(cells)) if side != 3 or index != 4]
    shifts = ((0, 0), (-1, 0), (1, 0), (0, -1), (0, 1),
              (-1, -1), (-1, 1), (1, -1), (1, 1))
    art = {index: [card_art(rgb, cells[index], dx, dy) for dx, dy in shifts] for index in playable}
    rankings = {index: [] for index in playable}
    scored = []
    for left, right in combinations(playable, 2):
        score = min(
            min(color_error(art[left][0], candidate) for candidate in art[right]),
            min(color_error(candidate, art[right][0]) for candidate in art[left]),
        )
        scored.append((score, left, right))
        rankings[left].append((score, right))
        rankings[right].append((score, left))

    pairs = []
    claimed = set()
    for score, left, right in sorted(scored):
        if left in claimed or right in claimed:
            continue
        left_choices = sorted(rankings[left])
        right_choices = sorted(rankings[right])
        if (score > 16 or left_choices[0][1] != right or right_choices[0][1] != left
                or min(left_choices[1][0], right_choices[1][0]) - score < 1.0):
            raise RuntimeError(f"Ambiguous match at cards {left + 1}, {right + 1}: "
                               f"{left_choices[:2]} / {right_choices[:2]}")
        pairs.append((left, right))
        claimed.update((left, right))
    return pairs


def card_has_gold(rgb, box):
    left, top, right, bottom = box
    x_positions = range(left + 15, right - 15, 2)
    bands = (range(top + 2, top + 8), range(bottom - 8, bottom - 2))
    return all(max(sum(hue_is_gold(rgb, x, y) for x in x_positions) for y in band)
               >= len(x_positions) * .75 for band in bands)


def check_matched(rgb, preview, side, completed):
    cells = boxes(side)
    for index, box in enumerate(cells):
        if side == 3 and index == 4:
            continue
        gold = card_has_gold(rgb, box)
        if gold != (index in completed):
            raise RuntimeError(f"Wrong gold-frame state at card {index + 1}")
        if gold:
            expected = card_art(preview, box)
            if color_error(expected, card_art(rgb, box)) > 8:
                raise RuntimeError(f"Matched picture changed at card {index + 1}")


def next_board(serial, side, completed_frame):
    deadline = time.monotonic() + 6
    while time.monotonic() < deadline:
        frame = focused_frame(serial)
        if (grid_matches(frame, side) and has_hint(frame, side)
                and color_error(frame, completed_frame) > 2
                and not any(card_has_gold(frame, box) for index, box in enumerate(boxes(side))
                            if side != 3 or index != 4)):
            return frame
        time.sleep(.15)
    raise RuntimeError(f"New {side}x{side} board did not appear after matching all pairs")


def run(serial, out, first_level, rounds):
    out.mkdir(parents=True, exist_ok=True)
    ready = focused_frame(serial)
    for level in range(first_level, first_level + rounds):
        side = 3 if level <= 3 else 4
        prefix = f"{level:02d}-{side}x{side}"
        path = lambda name: out / f"{prefix}-{name}.png"
        save_png(path("start"), ready)
        point, _ = hint_geometry(side)
        tap_board(serial, side, [point])
        preview = framebuffer(serial)
        save_png(path("hint"), preview)
        check_board(preview, side)
        pairs = match_pairs(preview, side)
        check_matched(preview, preview, side, set())

        frame = preview
        completed = set()
        cells = boxes(side)
        for start in range(0, len(pairs), 2):
            indices = [index for pair in pairs[start:start + 2] for index in pair]
            tap_board(serial, side, [center(cells[index]) for index in indices])
            frame = framebuffer(serial)
            save_png(path(f"matched-{start // 2 + 1}"), frame)
            check_board(frame, side)
            completed.update(indices)
            check_matched(frame, preview, side, completed)

        upcoming = 3 if level + 1 <= 3 else 4
        ready = next_board(serial, upcoming, frame)
        save_png(path("next"), ready)
        print(f"Level {level}: {len(pairs)} color-matched pairs, gold frames verified, "
              f"next board {upcoming}x{upcoming}", flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True, help="exact serial of the attached Galaxy Y")
    parser.add_argument("--level", required=True, type=int, choices=range(1, 1000), metavar="N", help="level already open in Pairs")
    parser.add_argument("--rounds", default=4, type=int, choices=range(1, 9))
    args = parser.parse_args()
    if not re.fullmatch(r"[a-zA-Z0-9._:-]+", args.serial):
        parser.error("invalid ADB serial")
    output = Path(__file__).resolve().parents[1] / "out" / "pairs-device"
    try:
        run(args.serial, output, args.level, args.rounds)
    except (OSError, RuntimeError, subprocess.SubprocessError, struct.error) as error:
        print(f"Pairs device check failed: {error}\nScreenshots: {output}", file=sys.stderr)
        return 1
    print(f"Screenshots: {output}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
