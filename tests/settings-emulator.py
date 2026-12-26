#!/usr/bin/env python3
"""Exercise the actual launcher and physical Menu on a dedicated API 10 AVD."""

import argparse
import re
import runpy
import time
from pathlib import Path

HELPERS = runpy.run_path(str(Path(__file__).with_name("puzzle-device.py")))
OUT = Path(__file__).resolve().parents[1] / "out" / "settings"
HOME = "local.kids/.Home"
SETTINGS = "com.android.settings/.Settings"


def main(serial):
    if not re.fullmatch(r"emulator-[0-9]+", serial):
        raise ValueError("An emulator serial is required")

    def adb(*args):
        return HELPERS["adb"](serial, *args).strip()

    if adb("shell", "getprop", "ro.kernel.qemu") != "1" or adb("shell", "getprop", "ro.build.version.sdk") != "10":
        raise ValueError("Use a dedicated Android 2.3 API 10 emulator")

    def check(component, label):
        window = adb("shell", "dumpsys", "window", "windows")
        focus = re.search(r"mCurrentFocus=Window\{[^}]+", window)
        package, name = component.split("/")
        if not focus or not any(f"{package}/{prefix}{name} " in focus[0] for prefix in ("", package)):
            raise RuntimeError(f"Expected {component} at {label}, got {focus and focus[0]}")
        frame = HELPERS["framebuffer"](serial)
        HELPERS["save_png"](OUT / f"{label}.png", frame)
        return frame

    def send(*events):
        reply = adb("emu", "event", "send", *events, "0:0:0")
        if "OK" not in reply:
            raise RuntimeError(reply)

    def return_home():
        adb("shell", "input", "keyevent", "4")
        time.sleep(1)
        check(HOME, "returned")

    OUT.mkdir(exist_ok=True, parents=True)
    baseline = check(HOME, "start")
    for _ in range(3):
        send("1:102:1", "0:0:0", "1:102:0")
        time.sleep(.28)
    check(HOME, "triple")
    for mode in ("short", "slide", "title", "menu"):
        menu = mode == "menu"
        check(HOME, mode + "-start")
        try:
            if menu:
                send("1:139:1")
            else:
                send("3:0:142", "3:1:26", "1:330:1")
            if mode == "short":
                time.sleep(2.4)
            elif mode == "slide":
                time.sleep(1)
                send("3:0:145", "3:1:165")
                time.sleep(2.3)
            else:
                time.sleep(1.4)
                progress = check(HOME, mode + "-progress")
                if progress[:80 * 240 * 3] == baseline[:80 * 240 * 3]:
                    raise AssertionError("Missing progress ring")
                time.sleep(1.85)
        finally:
            send("1:139:0" if menu else "1:330:0")
        time.sleep(1)
        if mode in ("title", "menu"):
            check(SETTINGS, mode + "-opened")
            return_home()
        else:
            check(HOME, mode + "-cancelled")
    print("API 10 verified triple Home, short hold, slide cancellation, title and Menu holds")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    main(parser.parse_args().serial)
