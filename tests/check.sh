#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
sh build.sh
sh build.sh --check
mkdir -p out/tests
javac --release 8 -Xlint:-options -encoding UTF-8 -d out/tests out/R.java PuzzleArt.java PuzzleDeck.java SettingsHold.java BookCatalog.java ColorRegions.java GemFlight.java PairDeck.java RailJourney.java tests/*.java
for test in PuzzleDeckTest CollectionTest SettingsHoldTest GemFlightTest PairDeckTest BookTest RailJourneyTest; do
    java -Djava.awt.headless=true -cp out/tests "local.kids.$test"
done
python3 tests/assets.py
sh tests/install.sh
jar=${ANDROID_HOME:-$HOME/.android/sdk}/platforms/android-10/android.jar
if [ ! -f "$jar" ]; then jar=out/compat/sdk/platforms/android-10/android.jar; fi
if [ -f "$jar" ]; then
    mkdir -p out/compat/classes
    javac -source 8 -target 8 -Xlint:-options -encoding UTF-8 -bootclasspath "$jar" -d out/compat/classes ./*.java out/R.java
    echo "All runtime sources compile against the Android 2.3 API 10 boot class path"
fi
export PATH="${ANDROID_HOME:-$HOME/.android/sdk}/build-tools/35.0.0:$PATH"
python3 - <<'PY'
from pathlib import Path
import hashlib, re, subprocess, zipfile
def aapt(*args):
    return subprocess.check_output(['aapt', 'dump', *args], text=True)
tracks = Path('Sound.java').read_text().split('GAME_TRACKS = {',1)[1].split('}',1)[0]
names = re.findall(r'R.raw.(music_\d+)',tracks)
assert len(names) == len(set(names)) == 10
names += ["music_03"]
assert len(set(names)) == 11
assert "R.raw.music_11" in tracks and names[4] == 'music_11'
assert hashlib.sha256(Path('res/raw/music_11.m4a').read_bytes()).hexdigest() == 'a2ea661faa9858c2f484c7c1dc9a774761001fdcefc23663b1f3575f0821f45a'
for name, app in [('out/spyrophone.apk','local.kids'), ('out/check/spyrophone.apk','local.kids.check')]:
    badges = aapt('badging', name)
    assert f"package: name='{app}'" in badges
    assert "sdkVersion:'10'" in badges and "targetSdkVersion:'10'" in badges
    manifest = aapt('xmltree', name, 'AndroidManifest.xml')
    assert 'E: uses-permission' not in manifest
    assert ('android.intent.category.HOME' in manifest) == (app == 'local.kids')
    assert 'android.intent.category.LAUNCHER' in manifest
    with zipfile.ZipFile(name) as apk:
        assert apk.testzip() is None
        assert apk.read('classes.dex')[:8] == b'dex\n035\0'
        inputs = ['res/raw/' + t + '.m4a' for t in names]
        assert len({hashlib.sha256(apk.read(i)).digest() for i in inputs}) == len(names)
        for i in inputs:
            assert apk.getinfo(i).compress_type == zipfile.ZIP_STORED
        assert not any(i.startswith('artwork/') for i in apk.namelist())
print('API 10, separate launcher and QA manifests, no permissions, eleven tracks including the supplied opening and DEX 035')
PY
python3 tests/audio.py
