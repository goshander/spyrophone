#!/usr/bin/env python3
"""Center the 36 generated animal portraits on matching ivory cards."""
from collections import deque
from pathlib import Path
import subprocess

HERE = Path(__file__).resolve().parent
DRAWABLES = HERE.parent.parent / "res" / "drawable-nodpi"
IVORY = bytes((255, 247, 229))
CARDS = {
    # original outline bounds as measured on each individual cell
    "forest": [
        (39, 70, 320, 291), (406, 85, 300, 281), (763, 32, 271, 343), (1090, 68, 333, 300),
        (34, 399, 327, 326), (378, 441, 341, 282), (756, 419, 279, 312), (1070, 452, 363, 274),
        (29, 788, 317, 272), (388, 802, 311, 256), (711, 780, 351, 277), (1083, 790, 329, 271),
    ],
    "zoo": [
        (24, 54, 332, 320), (363, 98, 372, 267), (748, 92, 310, 259), (1105, 43, 310, 321),
        (51, 416, 268, 285), (391, 418, 303, 280), (712, 421, 366, 265), (1089, 452, 334, 219),
        (9, 769, 385, 264), (434, 758, 249, 287), (734, 746, 328, 298), (1118, 749, 288, 292),
    ],
    "meadow": [
        (15, 62, 365, 277), (384, 48, 338, 292), (747, 78, 324, 262), (1115, 42, 291, 304),
        (9, 436, 375, 242), (405, 415, 294, 261), (746, 406, 310, 282), (1109, 385, 295, 313),
        (37, 750, 302, 302), (370, 748, 342, 306), (712, 773, 359, 274), (1100, 777, 312, 267),
    ],
}


def neighbors(pixel, width, count):
    if pixel % width:
        yield pixel - 1
    if pixel % width != width - 1:
        yield pixel + 1
    if pixel >= width:
        yield pixel - width
    if pixel < count - width:
        yield pixel + width


def connected(start, available, width, count):
    found = {start}
    pending = deque([start])
    available.remove(start)
    while pending:
        for index in neighbors(pending.popleft(), width, count):
            if index in available:
                found.add(index)
                available.remove(index)
                pending.append(index)
    return found


def isolate(rgb, width, height):
    count = width * height
    dark = {
        index for index, (red, green, blue) in enumerate(zip(rgb[0::3], rgb[1::3], rgb[2::3]))
        if 21 * red + 72 * green + 7 * blue < 14600
    }
    outline = set()
    while dark:
        component = connected(next(iter(dark)), dark, width, count)
        if len(component) > len(outline):
            outline = component
    outside = connected(0, set(range(count)) - outline, width, count)
    result = bytearray(rgb)
    for index in outside:
        result[index * 3:index * 3 + 3] = IVORY
    return result


def export(sheet, bounds, index):
    # a two-pixel source border gives the exterior flood fill room to run
    left, top, width, height = bounds
    width += 4
    height += 4
    size = f"{width}x{height}"
    crop = f"{size}+{left - 2}+{top - 2}"
    rgb = subprocess.check_output(
        ["magick", str(HERE / f"{sheet}.png"), "-crop", crop, "+repage", "-depth", "8", "rgb:-"]
    )
    subprocess.run(
        [
            "magick", "-size", size, "-depth", "8", "rgb:-",
            "-filter", "Mitchell", "-resize", "88x88", "-gravity", "center",
            "-background", "#fff7e5", "-extent", "108x108", "-strip",
            f"PNG24:{DRAWABLES / f'animal{index}.png'}",
        ],
        input=isolate(rgb, width, height),
        check=True,
    )


if __name__ == "__main__":
    index = 0
    for sheet, bounds in CARDS.items():
        for portrait in bounds:
            if index == 13:
                export("donkey", (235, 128, 784, 1000), index)
            else:
                export(sheet, portrait, index)
            index += 1
