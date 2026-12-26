# Music artwork

OpenAI ImageGen produced two six-instrument atlases and one menu banner. These are the original outputs, with the exact prompts saved beside them. [Pages three and four](extra/README.md) complete the 24-instrument soundboard.

- [Page one](first.png) and [prompt](first.txt), piano, guitar, violin, drum, trumpet, transverse flute
- [Page two](second.png) and [prompt](second.txt), saxophone, harp, tambourine, xylophone, balalaika, accordion
- [Menu banner](menu.png) and [prompt](menu.txt), acoustic guitar and trumpet with gold notes

Run `sh artwork/instruments/export.sh` from the repository root with ImageMagick installed. The script crops each instrument individually to preserve accessories and narrow ends, removes the ivory outside the instrument, and centers it proportionally on a transparent 108 × 108 tile. The ImageGen menu banner already has the required aspect ratio and is resized to 113 × 40 pixels.

[Compact bitmap preview](preview.png) shows all twelve sprites at 49 × 49 pixels. [SHA-256 checksums](SHA256SUMS) cover originals, prompts, exports, preview and export script.
