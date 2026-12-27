# Verification notes

## Version 3.2

- The Samsung accepted the signed update over 3.1 with the same application ID, user ID and first installation time. The installed APK matched the release byte for byte. The system launcher chooser was set to Spyrophone again. Home returned to it. ADB long presses on the header and Menu each opened Android Settings, then Back returned to Spyrophone. The system media volume was unchanged
- On a Samsung GT-S6102 running Android 2.3.6, the separate QA package completed two rides. [Six handset screenshots](rail-samsung.png) cover boarding, the freight train, the express, the vintage train, the pink passenger train and disembarking
- The handset check collected 187 frames over the two rides. Matching unobscured wheel centers against the 32-angle strips gave about 56 pixels of track per second at cruising speed. All four wheels returned to their starting angles at the station. A few legacy framebuffer reads contained black scan lines. Those frames and samples with a passenger in front of a wheel were excluded from the measurement
- An Android 35 emulator used a 240 × 320 game area, a temporary target of 24 and software rendering. The [silent 36-second screen recording](rail-drive-32.mp4) shows two rides. A complete ten-ride tour crossed all five expanded landscapes, met [28 trains](rail-visitors.png) and returned to the first stop. The train maintained a 23-pixel margin at the right edge
- [Leaving and returning](rail-resume-32.png) covered boarding, a passing train and disembarking. Android mixer diagnostics showed a single passing horn, no replay after return and simultaneous playback of the player's whistle, the next horn and music. Host audio on the emulator was off
- A separate emulator check restored the last winter leg near its final station. [Snowfall during arrival](rail-winter-32.png) remained visible across the screen on a fresh animation clock
- JVM tests exercised 348 complete tours at different frame intervals, including occasional 100 ms steps. The art test measures clockwise movement across every pair of wheel frames, including the loop boundary, and checks for a stable transparent silhouette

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
