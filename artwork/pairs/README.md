# Pairs artwork

OpenAI ImageGen produced three original 16-icon atlases for the matching game. The individual sprites follow each atlas in reading order. Their corresponding accessible names are listed in Play.java.

- [Food atlas](food.png) and [prompt](food.txt), cards 0–15
- [Toy atlas](toys.png) and [prompt](toys.txt), cards 16–31
- [Wildlife atlas](wildlife.png) and [prompt](wildlife.txt), cards 32–47

Run `sh artwork/pairs/export.sh` from the repository root with ImageMagick installed. The script crops each subject independently, normalizes its ivory surroundings, and fits the artwork proportionally inside an 84 × 84 area centered on a 108 × 108 tile. The tile corners are transparent and rounded. The same tile PNGs are used on both game board sizes.

The [44-pixel contact sheet](preview.png) shows all sprites at compact gameplay size. [SHA-256 checksums](SHA256SUMS) cover the original atlases, exact prompts, export script, preview and sprites.
