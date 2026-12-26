# Verification notes

## Version 3

- An Android 2.3.3 (API 10) ARM emulator with a 240 × 320 screen installed version 3 over version 1. The APK used the normal Home manifest. Both launcher pages and all eleven games were opened and closed. [Game screens](gingerbread.png)
- Repeated Home presses stayed on the launcher. Android opened its recent-app list on a sustained Home press. A three-second press on the header or Menu opened the system Settings activity. Short presses and a slide away stayed in the launcher. [Settings gesture](hold.png)
- The instrument soundboard was exercised on all four pages with 24 card taps and both navigation directions. [Instrument pages](music.png)
- An isolated Android 35 emulator used a 240 × 320 game area and the same game classes, with a temporary target of 24 and software rendering. A full railway tour covered ten rides, the five stations, all three stars per ride, oncoming trains and automatic boarding transitions. [Ten rides](routes.png) and [restoring three phases after exit](rail-resume.png)
- On that emulator the dragon collected 35 gems across all seven paths. The test read positions from screenshots, checked the five-slot HUD, left and reentered the first route and checked that a new wave began after each portal. [Flight sequence](flight-routes.png)
- [Picture collection](collection.png) includes the four puzzle grid sizes, a solved second 5 × 5 picture, the character gallery and a coloring example. The version 3 run solved 2 × 2, 3 × 3, 4 × 4 and two different 5 × 5 boards. The coloring captures include a page reopened from saved progress

## Hardware and earlier builds

The physical Samsung GT-S6102 runs Android 2.3.6. Earlier QA builds were exercised on this handset, including [five puzzle stages](puzzle-stages.png) and [flight profiling](performance.md). The first two launcher versions were installed in place. These observations are separate from the version 3 emulator results. Audio levels were inspected from the exported samples and app gains. The emulator tests ran with host audio disabled.

## Repeating checks

Run `sh tests/check.sh` from the project directory. This performs offline build, packaging, gameplay, artwork, audio and installer checks. It does not install an application.

Optional UI checks send input to a running test application. Use a disposable emulator or the separate test package with its own progress.

- `python3 tests/settings-emulator.py --serial emulator-5576` requires a dedicated 240 × 320 Android 2.3.3 emulator with the normal launcher selected as Home and visible. It opens Settings without changing any settings, then returns to the launcher
- `python3 tests/puzzle-device.py --serial SERIAL` reads the legacy framebuffer of a 240 × 320 device with the separate QA package open at the first puzzle. It solves five puzzles by matching pieces to the displayed hint and verifies the rounded result
- `python3 tests/pairs-device.py --serial SERIAL --level 1` is a matching-game check for the separate QA package on the same legacy screen
- `python3 tests/butterfly-emulator.py` expects the regular Butterfly game at zero catches in the isolated 240 × 320 Android emulator on port 5574. It uses ImageMagick and ADB screenshots

Older screenshots that show different menus, artwork or controls record earlier iterations.
