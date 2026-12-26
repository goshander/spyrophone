# Morning dragon flight panorama

OpenAI ImageGen produced [day-original.png](day-original.png). The original 2172 × 724 PNG is preserved byte for byte. [prompt.txt](prompt.txt) records the exact UTF-8 prompt without a trailing newline.

The [source tile](../sources/day_sky.png) is a 720 × 240, 8-bit RGB PNG. The complete image was resized with the Mitchell filter. A vertical resize around row 172 lowers the windmill sails into the bottom quarter: input rows 0–148 map to output rows 0–172, and input rows 148–239 map to output rows 172–239. A 12-pixel cosine taper at each horizontal edge brings the first and last RGB columns to the same value at each row. The PNG was exported losslessly at compression level 9 without ancillary metadata.

The exported tile and a two-tile repeat were visually inspected at export size. The wrap columns match pixel for pixel. A 240 × 320 preview with the existing dragon composited at game scale was also visually checked.

## SHA-256

```text
8c203d9c97d0b7e1bfb49f0d8769d66b7b177e7d1ddc714ab4003226b141f91e  day-original.png
4db2b8e4f3997be8745f760312aa4f960be27c760a7a290319e291bc8b01146c  prompt.txt
c10e7d856684de9bf5f9fe7796d2325b393b951c8023c0a2584c7bb87750597d  ../sources/day_sky.png
```
