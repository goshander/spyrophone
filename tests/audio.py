"""Validate the mappings and decoded audio shipped with Spyrophone."""

import hashlib
import json
import re
import subprocess
import wave
from array import array
from math import log10, sqrt
from pathlib import Path
from sys import byteorder

ROOT = Path(__file__).resolve().parents[1]
RAW = ROOT / "res/raw"
SOUNDS = ROOT / "artwork/sounds"
SOUND_JAVA = (ROOT / "Sound.java").read_text()
TITIPO_HASH = "a2ea661faa9858c2f484c7c1dc9a774761001fdcefc23663b1f3575f0821f45a"


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def resources(source, field, kind):
    match = re.search(rf"\b{field}\s*=\s*\{{([^}}]*)\}}", source)
    assert match, f"missing Java array {field}"
    return re.findall(rf"R\.{kind}\.(\w+)", match[1])


def has_code(source, snippet):
    assert re.sub(r"\s+", "", snippet) in re.sub(r"\s+", "", source), snippet


def read_effect(path):
    with wave.open(str(path), "rb") as wav:
        assert (wav.getnchannels(), wav.getsampwidth(), wav.getframerate()) == (1, 2, 22050), path
        frames = wav.getnframes()
        samples = array("h", wav.readframes(frames))
    assert len(samples) == frames and frames > 0, path
    if byteorder == "big":
        samples.byteswap()
    peak = 20 * log10(max(map(abs, samples)) / 32768)
    rms = 20 * log10(sqrt(sum(sample * sample for sample in samples) / frames) / 32768)
    assert -40 < rms < -18 and peak <= -8, (path, rms, peak)
    return 1000 * frames / 22050, rms, peak


def check_effects():
    animals = [f"voice{i}" for i in range(36)]
    instruments = [f"instrument{i}" for i in range(24)]
    visitors = [
        "horn_freight", "horn_shunter", "horn_work", "horn_express",
        "horn_pink", "horn_commuter", "horn_steam",
    ]
    other = ["toot", "portal"]
    effects = animals + instruments + visitors + other
    assert resources(SOUND_JAVA, "ANIMALS", "raw") == animals
    assert resources(SOUND_JAVA, "INSTRUMENTS", "raw") == instruments
    assert resources(SOUND_JAVA, "VISITOR_HORNS", "raw") == visitors
    assert resources((ROOT / "PuzzleArt.java").read_text(), "ANIMALS", "drawable") == [
        f"animal{i}" for i in range(36)
    ]
    assert resources((ROOT / "Instruments.java").read_text(), "ART", "drawable") == instruments
    has_code(SOUND_JAVA, "effect(ANIMALS[index], .74f, 1f);")
    has_code(SOUND_JAVA, "effect(INSTRUMENTS[index], .62f, 1f);")
    has_code(SOUND_JAVA, "effects = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);")
    has_code(SOUND_JAVA, "visitorEffects = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);")
    has_code(SOUND_JAVA, "visitorEffects.play(sample, .47f, .47f, 1, 0, 1f);")
    has_code((ROOT / "Railway.java").read_text(), "Sound.visitor(trip.consist[0]);")
    has_code((ROOT / "Bonus.java").read_text(), "Sound.animal(target);")
    has_code((ROOT / "Instruments.java").read_text(), "Sound.instrument(index);")
    for effect, caller in [("toot", "Railway.java"), ("portal", "Flight.java")]:
        has_code(SOUND_JAVA, f"void {effect}() {{ effect(R.raw.{effect}, .55f, 1f); }}")
        has_code((ROOT / caller).read_text(), f"Sound.{effect}();")

    manifest = json.loads((SOUNDS / "manifest.json").read_text())
    prompts = json.loads((SOUNDS / "prompts.json").read_text())
    assert set(manifest) == set(prompts) == set(effects)
    assert {path.stem for path in (SOUNDS / "original").glob("*.wav")} == set(effects)
    source_hashes = set()
    output_hashes = set()
    visitor_hold = re.search(r"\bVISITOR_HOLD_MS\s*=\s*(\d+);", SOUND_JAVA)
    assert visitor_hold
    for name in effects:
        entry = manifest[name]
        for field in ("caption", "seconds"):
            assert entry[field] == prompts[name][field], (name, field)
        source_hash = digest(SOUNDS / "original" / f"{name}.wav")
        assert source_hash == entry["sourceSha256"], name
        source_hashes.add(source_hash)
        output = RAW / f"{name}.wav"
        output_hash = digest(output)
        assert output_hash == entry["outputSha256"], name
        output_hashes.add(output_hash)
        duration, rms, peak = read_effect(output)
        maximum = 1070.5 if name in animals else 1950.5
        assert 100 < duration <= maximum, (name, duration)
        if name in visitors:
            assert duration < int(visitor_hold[1]), (name, duration)
        assert abs(duration - entry["durationMs"]) <= 0.51, name
        assert abs(rms - entry["rmsDb"]) < 0.03, (name, rms)
        assert abs(peak - entry["peakDb"]) < 0.03, (name, peak)
    assert len(source_hashes) == len(output_hashes) == len(effects)
    common = ["tap", "star", "crystal"]
    for name in common:
        read_effect(RAW / f"{name}.wav")
    assert {path.stem for path in RAW.glob("*.wav")} == set(effects + common)
    print("36 animal, 24 instrument, 7 visitor, 2 adventure and 3 interface effects verified")


def check_music():
    games = resources(SOUND_JAVA, "GAME_TRACKS", "raw")
    assert games == [f"music_{i:02}" for i in (7, 6, 8, 10, 11, 9, 4, 5, 1, 2)]
    has_code(SOUND_JAVA, "int INSTRUMENT_GAME = 10;")
    has_code(SOUND_JAVA, "int RAIL_GAME = 4;")
    has_code(SOUND_JAVA, "int ANIMAL_GAME = 6;")
    has_code(SOUND_JAVA, """if (currentGame == RAIL_GAME) return .19f;
                           if (currentGame == ANIMAL_GAME) return .30f;
                           return .38f;""")
    has_code(SOUND_JAVA, "musicVolume() * (ducked ? .25f : quietMusic ? .42f : 1f)")
    for path in ROOT.glob("*.java"):
        assert not re.search(r"\b(setStreamVolume|adjustStreamVolume|adjustVolume)\s*\(", path.read_text()), path
    has_code(SOUND_JAVA, """final int nextTrack = game == INSTRUMENT_GAME ? 0
            : game >= 0 && game < GAME_TRACKS.length ? GAME_TRACKS[game] : R.raw.music_03;""")
    has_code(SOUND_JAVA, "boolean play = active && focused && track != 0;")
    home = (ROOT / "Home.java").read_text()
    actors = re.search(r"\bGAMES\s*=\s*\{([^}]*)\}", home)
    assert actors and re.findall(r"(\w+)\.class", actors[1])[10] == "Instruments"
    has_code(home, 'new Intent(Home.this, GAMES[id]).putExtra("game", id)')

    tracks = games + ["music_03"]
    assert {path.name for path in RAW.iterdir() if path.is_file()} == {
        *(f"{name}.m4a" for name in tracks),
        *(path.name for path in RAW.glob("*.wav")),
    }
    paths = [RAW / f"{name}.m4a" for name in tracks]
    assert len({digest(path) for path in paths}) == 11
    for path in paths:
        result = subprocess.check_output([
            "ffprobe", "-v", "error", "-show_entries",
            "stream=codec_name,profile,sample_rate,channels,bit_rate,duration",
            "-of", "json", str(path),
        ], text=True)
        stream, = json.loads(result)["streams"]
        assert (stream["codec_name"], stream["profile"], stream["sample_rate"], stream["channels"]) == (
            "aac", "LC", "32000", 1
        ), (path, stream)
        assert 60000 <= int(stream["bit_rate"]) <= 68000, (path, stream["bit_rate"])
        result = subprocess.run([
            "ffmpeg", "-hide_banner", "-nostdin", "-xerror", "-i", str(path),
            "-af", "ebur128=peak=true,volumedetect", "-f", "null", "-",
        ], text=True, capture_output=True, check=True).stderr
        peak = float(re.search(r"max_volume:\s+(-?[\d.]+) dB", result)[1])
        rms = float(re.search(r"mean_volume:\s+(-?[\d.]+) dB", result)[1])
        assert -35 < rms < -17 and peak <= -4, (path, rms, peak)
        duration = float(stream["duration"])
        if path.stem == "music_11":
            assert digest(path) == TITIPO_HASH, path
            assert abs(duration - 36) < 0.01, duration
            integrated = float(re.findall(r"^\s*I:\s+(-?[\d.]+) LUFS", result, re.M)[-1])
            assert abs(integrated - (-26.1)) <= 0.2, integrated
        else:
            assert 39 <= duration <= 65, (path, duration)
    print("11 distinct AAC-LC tracks verified, including the 36-second Titipo opening, with no background track for Instruments")


if __name__ == "__main__":
    check_effects()
    check_music()
