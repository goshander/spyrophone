# Animal matching portraits

The first three ImageGen originals provide 12 portraits each. The new [donkey](donkey.png) from a [separate generation](donkey.txt) replaces the elephant in slot 13 so every answer has its own sound. The corresponding text files preserve the prompts. The exports follow each atlas in reading order, with forest numbered 0–11, zoo 12–23, and meadow 24–35. `PuzzleArt.ANIMAL_NAMES` holds the matching accessible names.

- [Forest source](forest.png) and [prompt](forest.txt)
- [Zoo source](zoo.png) and [prompt](zoo.txt)
- [Meadow source](meadow.png) and [prompt](meadow.txt)

Run `python3 artwork/animals/export.py` from the repository root with ImageMagick installed. The script crops each measured outline independently, retains the dominant connected outline and its enclosed colors, and sets the exterior to #FFF7E5. Each subject is resized proportionally within 88 × 88 pixels and centered in a 108 × 108 PNG.

[Contact sheet](preview.png) shows all 36 portraits at 52 × 52 pixels before the Android card borders are drawn. [SHA-256 checksums](SHA256SUMS) cover source sheets, exact prompts, and output sprites.
