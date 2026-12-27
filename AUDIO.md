# Spyrophone audio

Playback works offline from bundled resources. The launcher plays the lullaby, and ten games each have a separate track. The Instruments screen has no background music so children can hear the instrument samples on their own. The eleven bundled tracks include ten stock instrumentals under CC0 1.0 and the user-supplied Titipo opening song. The [stock manifest](credits/stock.json) links the authors' source pages, downloaded license evidence and hashes for the Android files. The music was converted from the project's authorized local stock library.

| Screen | Game ID | Resource | Work and artist |
| --- | ---: | --- | --- |
| Home | absent | `music_03.m4a` | [Happy Lullaby (song17)](https://opengameart.org/content/happy-lullaby-song17), The Cynic Project / cynicmusic |
| Pairs | 0 | `music_07.m4a` | [Town Theme RPG](https://opengameart.org/content/town-theme-rpg), Alex Smith (cynicmusic / The Cynic Project) |
| Colors | 1 | `music_06.m4a` | [Another August](https://opengameart.org/content/another-august), Alex Smith (cynicmusic / The Cynic Project) |
| Butterfly | 2 | `music_08.m4a` | [A New Town (RPG Theme)](https://opengameart.org/content/a-new-town-rpg-theme), Alex Smith (cynicmusic / The Cynic Project) |
| Crystals | 3 | `music_10.m4a` | [Icy Realm - (Seven and Eight)](https://opengameart.org/content/icy-realm-seven-and-eight), Alex Smith (cynicmusic / The Cynic Project) |
| Titipo | 4 | `music_11.m4a` | Titipo Titipo Opening Song, supplied cartoon recording |
| Puzzles | 5 | `music_09.m4a` | [Calm Piano 1 (Vaporware)](https://opengameart.org/content/calm-piano-1-vaporware), Alex Smith (cynicmusic / The Cynic Project) |
| Animals | 6 | `music_04.m4a` | [Shop Theme](https://opengameart.org/content/shop-theme), Cleyton Kauffman |
| Stars | 7 | `music_05.m4a` | [Snow City Theme](https://opengameart.org/content/snow-city-theme), Tarush Singhal AKA Faccio |
| Coloring book | 8 | `music_01.m4a` | [Children's March Theme](https://opengameart.org/content/childrens-march-theme), Cleyton Kauffman |
| Dragon flight | 9 | `music_02.m4a` | [Crystal Beach](https://opengameart.org/content/crystal-beach), iamoneabe |
| Instruments | 10 | None | Twenty-four isolated instrument effects |

The tap, win and crystal sounds come from the CC0 [Kenney Interface Sounds pack](https://kenney.nl/assets/interface-sounds). The in-repository [effects manifest](credits/stock.json) documents the pack's original download, hashes and license evidence.

| Resource | Repository input | Original clip |
| --- | --- | --- |
| `tap.wav` | `tap.wav` | `Audio/click_001.ogg` |
| `star.wav` | `star.wav` | `Audio/confirmation_002.ogg` |
| `crystal.wav` | `credits/licenses-effects/interface-sounds/Audio/confirmation_001.ogg` | `Audio/confirmation_001.ogg` |

## Titipo recording

The Titipo game uses a copyrighted recording supplied by the user for personal use. The only Titipo music packaged is the corrected opening song. The original recording metadata names Titipo Titipo as the artist. The MP3 is kept outside this project. The Android file is a shortened excerpt with no verified open license.

| File | SHA-256 |
| --- | --- |
| Original MP3 | `c757107bcd8ffd2c54caaa765cc868ba18751fff137f00694e9138ac606a4cb1` |
| Bundled `res/raw/music_11.m4a` | `a2ea661faa9858c2f484c7c1dc9a774761001fdcefc23663b1f3575f0821f45a` |

The export uses 36 seconds of the supplied opening, from 4.42 to 40.42 seconds. It downmixes to mono, lowers file gain by 0.4 dB and adds short fades at both ends. The FFmpeg command runs from `kids-home` with `source_mp3` set to the supplied filename.

```sh
ffmpeg -i "$source_mp3" -map 0:a:0 -vn -map_metadata -1 \
  -af 'atrim=start=4.42:end=40.42,asetpts=PTS-STARTPTS,pan=mono|c0=0.5*c0+0.5*c1,aresample=32000,volume=-0.4dB,afade=t=in:st=0:d=0.012,afade=t=out:st=35.94:d=0.06' \
  -c:a aac -profile:a aac_low -b:a 64k -movflags +faststart res/raw/music_11.m4a
```

## Generated effects

The Sound plugin generated 36 isolated animal sounds, 24 instrument samples, seven passing train horns and two adventure effects. Titipo's train whistle plays on departure or when the player taps the train, and the dragon flight portal has its own sound. Original WAV files, generation prompts, source and export hashes, and measured export levels are recorded with the assets. [Originals](artwork/sounds/original), [prompts](artwork/sounds/prompts.json), [manifest](artwork/sounds/manifest.json)

Each passing engine has a separate cue for freight, shunting, work, express, pink passenger, blue commuter or steam service. The horns last 1,006 to 1,950 ms and measure −24 dBFS RMS before playback gain.

For quiet species, cues include associated foley such as movement and wing sounds. The exported clips use 22.05 kHz mono 16-bit PCM. Animal sounds last 212 to 1,070 ms, and instrument samples last 488 to 1,950 ms. The train whistle is 794 ms and the portal is 1,195 ms. Generated clips peak at or below −9.9 dBFS before playback gain.

## Playback and checks

All tracks use 32 kHz mono AAC-LC at about 64 kbps. Music loops at a gain of 0.38 except in Titipo (0.19, down 6 dB) and Animals (0.30, down 2 dB). During a successful animal cue, its backing track drops to 0.126 for 1,080 ms. A separate Android ducking request reduces the base gain to one quarter. These changes apply inside the app. No code changes the device volume.

The main effects channel plays one sound at a time. A second channel in Titipo plays the visiting engine at 0.47 so the player can whistle back without interrupting the greeting. Animal cues play at 0.74 (up 1.5 dB), instruments and wins at 0.62, taps at 0.65, crystals, the train whistle and the portal at 0.55. The sixteen crystals use sixteen playback rates of the same confirmation recording. The soundboard loads the 24 samples on entry and unloads them on exit. Only the current animal sound is kept ready for a correct answer.

The stock music lasts 39.52 to 64.00 seconds per track and measures −23.5 to −19.7 dBFS RMS before app gain. Its decoded sample peaks are at or below −4.4 dBFS. The current Titipo opening measures −26.1 LUFS integrated, compared with −23.5 LUFS for the previous export. It measures −25.9 dBFS RMS and −13.9 dBTP before app gain.

Run `python3 tests/audio.py` from `kids-home` with FFmpeg and FFprobe installed. The check validates the resource mappings, manifest hashes, decoded formats, durations and levels. It checks eleven distinct music tracks and confirms that the Instruments screen selects no background track. The full `tests/check.sh` script also checks packaging in both APKs.
