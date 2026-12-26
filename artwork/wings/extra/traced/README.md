# Hand-traced Super Wings coloring pages

These vector drawings were traced by hand using the two supplied stills as visual references. The black contours are authored Bézier paths with closed shapes for the window and face panels, wings, arms, gloves, leg joints and boots. Small accents remain optional under the app's 100-pixel required-region threshold.

| Runtime page | Traced source | Supplied reference | Required / paintable |
| --- | --- | --- | --- |
| `line46.png` | [jett.svg](jett.svg) | [Jett waving with an open glove](../jett.png) | 13 / 31 |
| `line47.png` | [white-plane.svg](white-plane.svg) | [White aircraft at far right of the formation](../squad.png) | 15 / 24 |

The source SVGs stay outside the APK. Export by rendering to 808×808 with `rsvg-convert`, downsampling with Lanczos to 202×202, and writing an opaque 8-bit grayscale PNG with stripped metadata. The [blank and filled 202×202 previews](preview.png) were visually inspected. A desktop JVM using the game's ColorRegions implementation filled and recolored each region, checked that the exterior and black outlines were protected, saved and restored each colored image pixel for pixel, and undid all strokes to recover the blank page.

[SHA256SUMS](SHA256SUMS) records the references, the authored SVGs and the two runtime PNGs.
