"""Verify local art, credits and packaged resources without network access."""

import hashlib
import json
import re
import struct
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
ARTWORK = ROOT / "artwork"
DRAWABLE = ROOT / "res/drawable-nodpi"
CREDITS = ROOT / "credits"


def verify(path, expected):
    assert ROOT in path.resolve().parents and path.is_file(), path
    assert hashlib.sha256(path.read_bytes()).hexdigest() == expected, path


def check_art():
    count = 0
    for sums in ARTWORK.rglob("SHA256SUMS"):
        for line in sums.read_text().splitlines():
            value, name = line.split(None, 1)
            verify(sums.parent / name, value)
            count += 1
    scenery = ARTWORK / "journeys/scenery"
    routes = json.loads((scenery / "manifest.json").read_text())["assets"]
    assert len(routes) == 5
    for route in routes:
        verify(scenery / route["source"], route["sourceSha256"])
        verify(scenery / route["firstPanel"], route["firstPanelSha256"])
        verify(scenery / route["extension"], route["extensionSha256"])
        verify(scenery / route["runtime"], route["runtimeSha256"])
        assert route["runtime"] == f'../../../res/drawable-nodpi/scene{route["route"]}.png'
    code = "\n".join(f.read_text() for f in ROOT.glob("*.java"))
    code += (ROOT / "AndroidManifest.xml").read_text()
    required = set(re.findall(r"(?:R\.drawable\.|@drawable/)(\w+)", code))
    present = {f.stem for f in DRAWABLE.glob("*.png")}
    assert present == required, present ^ required
    shapes = {"rail_lead": (90, 65), "rail_coach": (114, 47)}
    shapes.update({f"scene{i}": (1368, 276) for i in range(5)})
    shapes.update({"rail_smile": (72, 9), "rail_riders": (90, 9)})
    shapes.update({"rail_wheel13": (13 * 32, 13), "rail_wheel11": (11 * 32, 11), "rail_paws": (8 * 9, 9)})
    stock = [(70, 41), (70, 40), (70, 42), (70, 32), (70, 39), (70, 36), (51, 44),
             (70, 34), (53, 44), (62, 38), (62, 38), (63, 34), (70, 30), (70, 36), (70, 36)]
    shapes.update({f"railfriend{i}": size for i, size in enumerate(stock)})
    shapes.update({f"instrument{i}": (108, 108) for i in range(24)})
    for name in sorted(present):
        data = (DRAWABLE / (name + ".png")).read_bytes()
        assert data[:8] == b"\x89PNG\r\n\x1a\n", name
        width, height = struct.unpack_from(">II", data, 16)
        if name in shapes:
            assert (width, height) == shapes[name], name
        if name.startswith(("railfriend", "rail_wheel", "rail_paws")):
            assert data[25] == 6, f"{name} must preserve RGBA transparency"
    with ZipFile(ROOT / "out/spyrophone.apk") as apk:
        pngs = {Path(p).stem for p in apk.namelist() if p.endswith(".png")}
        assert pngs == present, pngs ^ present
    print(f"{count} source and export hashes, {len(present)} PNG resources and five panoramas verified")


def check_credits():
    stock = json.loads((CREDITS / "stock.json").read_text())
    assert set(stock["music"]) == {f"music_{i:02}.m4a" for i in range(1, 11)}
    assert set(stock["effects"]) == {"tap.wav", "star.wav", "crystal.wav"}
    assert (CREDITS / stock["licenseText"]).is_file()
    for name, item in stock["music"].items():
        assert item["license"] == "CC0-1.0" and item["author"] and item["sourcePage"]
        assert (CREDITS / item["licenseEvidence"]).is_file()
        verify(ROOT / "res/raw" / name, item["androidSha256"])
    for name, item in stock["effects"].items():
        verify(CREDITS / item["source"], item["sourceSha256"])
        verify(ROOT / "res/raw" / name, item["androidSha256"])
    for field in ("page_evidence", "license_evidence"):
        assert (CREDITS / stock["kenney"][field]).is_file()
    print("Stock music, Kenney effects and their source credits verified")


if __name__ == "__main__":
    check_art()
    check_credits()
