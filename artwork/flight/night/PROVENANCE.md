# Arctic night panorama

Generated on 2026-12-26 with built-in OpenAI ImageGen. [The sunset panorama](../sources/sky.png) was the generation reference for pixel-art treatment and composition. [The lavender dragon frame](../../archive/flight/fly0.png) was inspected to check contrast requirements. [The prompt](prompt.txt) preserves the exact UTF-8 bytes with no trailing newline.

[The original](night-sky-original.png) is unchanged at 2172 × 724. The scene uses the full width and height. For the [source export](../sources/night_sky.png), ImageMagick resized the source bands at rows [0, 360), [360, 519), and [519, 724) to 720 × 120, 720 × 60, and 720 × 60 using Mitchell filtering. This lowers the tips of the highest pines to the start of the bottom quarter while preserving the upper aurora. Each outer column was adjusted to the rounded mean of both edges, with its per-channel correction fading inward across 16 pixels using smoothstep. The export is an optimized lossless 8-bit RGB PNG, 720 × 240 and 149,221 bytes.

Inspected as a single tile and with the join between two adjacent tiles centered in a 720 × 240 view. Pixel comparison found zero differing pixels between the terminal columns.

## SHA-256

```text
33dd233448e9df14765e748232fbd70e140589d67c4d8f4a2296e77d005d98f2  night-sky-original.png
54b5d751b9de5cc1d35f1c593cc5646dd9f314317d3aba5aee6a5b702114160f  prompt.txt
e43b4a2f4138552eb1d4228a31495db0d687c9d341ac449d01cf1ae82d218d5d  ../sources/night_sky.png
```
