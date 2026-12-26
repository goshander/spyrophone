# Additional instrument artwork

The built-in OpenAI ImageGen tool generated the two six-instrument atlases used in the app using [the first atlas](../first.png) as a style reference. The PNG files here preserve the original generations and the adjacent text files contain the prompts.

- [Page three](third.png) and [prompt](third.txt) cover triangle, maracas, handbell, cymbals, castanets and bongos
- [Page four](fourth.png) and [prompt](fourth.txt) cover cello, trombone, clarinet, bagpipes, pipe organ and banjo

The first page-four generation had an opaque backdrop. Its [original](fourth-opaque.png) and [prompt](fourth-opaque.txt) are preserved alongside the transparent replacement.

Run `sh artwork/instruments/extra/export.sh` with ImageMagick installed to recreate the 108 × 108 transparent tiles. [The compact preview](preview.png) shows the results at the 49 × 49 pixel image size and uses the game's ivory card color. [SHA-256 checksums](SHA256SUMS) cover originals, prompts, exports, preview and export script.
