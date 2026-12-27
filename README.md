# Spyrophone · Спайрофон

An offline, Russian-language home screen with eleven small games for preschoolers. Designed for a Samsung Galaxy Y Duos GT-S6102 with Android 2.3.6 and a 240 × 320 screen. The project uses Java, the Android SDK and local media. It has no ads, trackers, network access or requested permissions.

[Download the APK](https://github.com/goshander/spyrophone/releases/latest) · [Artwork](artwork/README.md) · [Audio credits](AUDIO.md) · [Asset disclaimer](ASSET_DISCLAIMER.md)

![The launcher and all eleven games running on Android 2.3 at 240 by 320](evidence/gingerbread.png)

## Playing

Choose a card to start. Tap **Еще игры** for the second shelf. The games use large targets and allow retries without a timer or a game-over screen.

| Card | How to play |
| --- | --- |
| Пары | Match cards from 48 illustrations. The board grows from 3 × 3 with a hint star to 4 × 4 after three rounds |
| Цвета | Find the matching paint splashes on a 5 × 5 board |
| Бабочка | Catch twelve kinds of butterflies across six animated meadows. The scenery changes every ten catches |
| Кристаллы | Repeat the glowing sequence. The grid grows from 2 × 2 to 3 × 3 and then 4 × 4 |
| Раскраска | Pick one of 48 pictures, color enclosed regions and undo taps. Each picture keeps its own colors |
| Музыка | Tap any of 24 instruments on four pages to hear it by itself |
| Титипо | Tap three passengers to board. The train departs and unloads automatically. Watch for waving passengers and tap Titipo to whistle back at passing friends |
| Пазлы | Swap pieces or open the picture for a hint. The 60-picture deck advances through 2 × 2, 3 × 3, 4 × 4 and 5 × 5, then stays at 5 × 5 |
| Зверята | Find the matching portrait among the animals. Each of the 36 answers has its own sound |
| Звезды | Count one to ten stars and choose from ten shuffled answers |
| Спайро | Guide the little dragon to five gems. Missed gems return and a gem waits when the player pauses to think |

[Titipo in motion](evidence/rail-drive-32.mp4) · [Oncoming trains](evidence/rail-visitors.png) · [Four instrument pages](evidence/music.png) · [Puzzles and coloring](evidence/collection.png) · [Flight measurements](evidence/performance.md)

## Installing and returning to Android

Install the signed APK from [Releases](https://github.com/goshander/spyrophone/releases) or build it locally. Open it like an app, or press Home, enable the default checkbox and select **Спайрофон**. After an update Android 2.3 may ask for the default again.

On the home screen, **hold the title or dragon portrait for three seconds** to open Android Settings. A gold ring shows progress. Releasing early or sliding away cancels the gesture. Holding the physical **Menu** key for three seconds also works when Android passes that key to the launcher. Android [reserves the Home key](https://developer.android.com/reference/android/view/KeyEvent#KEYCODE_HOME). Repeated Home presses do not open Settings.

To restore the stock launcher, open Android Settings, go to Applications, Manage applications, Spyrophone, then clear the app's defaults and press Home. Keep the system launcher installed. Spyrophone provides a simplified home screen without enforcing a parental lock.

## Local build

Tested with JDK 21, Android SDK Platform 34, Build Tools 35.0.0 and Platform Tools. Set `ANDROID_HOME` to the SDK location. All runtime artwork and audio are already exported. You do not need a connected phone or an asset generation service to build.

```sh
sh build.sh
sh build.sh --check
```

| Output | Android package | Behavior |
| --- | --- | --- |
| `out/spyrophone.apk` | `local.kids` | Home and regular launcher entry |
| `out/check/spyrophone.apk` | `local.kids.check` | Separate progress, no Home registration |

Both variants target API 10, use DEX 035 and carry a v1 signature. The build prefers an existing key in `.signing/`, then the local Android debug key. If neither exists it creates an ignored development key under `.signing/`. You can override the keystore, alias and password with `SPYROPHONE_KEYSTORE`, `SPYROPHONE_KEY_ALIAS` and `SPYROPHONE_KS_PASS`. Keep your signing key private. In-place updates require the same package and signing certificate. A local build made with a different key can be tested using `--check` without disturbing an installed release.

The published build keeps the original installation's local Android development certificate to preserve progress. Use `sh tests/release.sh path/to/file.apk` to check a downloaded release against that certificate, version 3.2, the Home manifest, API 10 support and the absence of permissions. This check is expected to reject older releases and builds signed with any other key.

For the original Samsung target, `sh install.sh` verifies the APK, the single connected phone, its model and Android version before updating with data preserved. Select a device explicitly with `SPYROPHONE_SERIAL` if multiple devices are connected. The optional `--remove-check` removes the test app only after comparing the installed test APK byte for byte with the local one.

## Checks

Run `sh tests/check.sh` with Python 3, FFmpeg and FFprobe available. It builds both packages, runs JVM gameplay tests, verifies art and sound mappings, checks installer safeguards against a mock device, and inspects the final manifest, DEX and audio packaging. If the Android 2.3.3 (API 10) platform jar is installed under `platforms/android-10`, it additionally compiles all runtime code against Android 2.3.3.

[Verification notes](evidence/README.md) distinguish the physical handset from emulator runs and list the optional interaction tests. The installer and the games never increase the system volume.

This is an unofficial fan project. The franchise designs and the supplied cartoon theme have separate rights holders. Read the [asset disclaimer](ASSET_DISCLAIMER.md) before reuse.
