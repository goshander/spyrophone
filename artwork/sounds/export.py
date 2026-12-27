"""Trim and normalize the saved Sound takes for the Galaxy Y."""
from pathlib import Path
import hashlib
import json
import wave
import numpy as np
from scipy.signal import resample_poly
from scipy.ndimage import maximum_filter1d, uniform_filter1d

ROOT = Path(__file__).resolve().parent
RUNTIME = ROOT.parent.parent / 'res/raw'


def file_hash(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def export(name, data):
    origin = ROOT / 'original' / (name + '.wav')
    with wave.open(str(origin), 'rb') as clip:
        assert clip.getframerate() == 48000 and clip.getsampwidth() == 2
        channels = clip.getnchannels()
        samples = np.frombuffer(clip.readframes(clip.getnframes()), '<i2')
        mono = samples.reshape(-1, channels).mean(axis=1) / 32768
    signal = resample_poly(mono, 147, 320)
    rate = 22050
    peak = np.max(np.abs(signal))
    assert peak > .001, name
    # preserve the onset of the sound and its natural quiet tail
    active = np.nonzero(np.abs(signal) > peak * .024)[0]
    if name == 'horn_freight':
        # use the first complete blast, before the locomotive repeats it
        active = active[active < int(1.48 * rate)]
    if name == 'horn_steam':
        # retain the breathy whistle release on a short pass
        signal = resample_poly(signal, 4, 5)
        active = np.nonzero(np.abs(signal) > peak * .045)[0]
    start = max(0, active[0] - int(.014 * rate))
    limit = 1.07 if name.startswith('voice') else 1.95
    end = min(active[-1] + int(.065 * rate), start + int(limit * rate), len(signal))
    audio = signal[start:end].copy()
    tail = min(len(audio) // 3, int(rate * (.15 if end < active[-1] else .03)))
    audio[:20] *= np.linspace(0, 1, 20)
    audio[-tail:] *= np.linspace(1, 0, tail)
    # tame brief isolated peaks in the foley before matching levels
    rms = np.mean(audio ** 2) ** .5
    if np.max(np.abs(audio)) > 6 * rms:
        envelope = maximum_filter1d(np.abs(audio), size=265)
        attenuation = np.maximum(1, envelope / (3.4 * rms)) ** -.58
        audio *= uniform_filter1d(attenuation, 81)
        rms = np.mean(audio ** 2) ** .5
    target = -24 if name in ('toot', 'voice27') or name.startswith('horn_') else -22.5
    gain = min(10 ** (target / 20) / rms, .32 / np.max(np.abs(audio)))
    audio *= gain
    path = RUNTIME / (name + '.wav')
    with wave.open(str(path), 'wb') as out:
        out.setparams((1, 2, rate, 0, 'NONE', 'not compressed'))
        out.writeframes(np.round(audio * 32767).astype('<i2').tobytes())
    stats = dict(sourceSha256=file_hash(origin), outputSha256=file_hash(path),
                 durationMs=round(1000 * len(audio) / rate), rmsDb=round(20 * np.log10(rms * gain), 2),
                 peakDb=round(20 * np.log10(np.max(np.abs(audio))), 2))
    print(name, stats['durationMs'], stats['rmsDb'], stats['peakDb'])
    return dict(data, **stats)


if __name__ == '__main__':
    source = json.loads((ROOT / 'prompts.json').read_text())
    manifest = {name: export(name, prompt) for name, prompt in source.items()}
    (ROOT / 'manifest.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + '\n')
