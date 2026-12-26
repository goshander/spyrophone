# Coloring book artwork

Generated with the built-in OpenAI ImageGen tool on 2026-12-26. The source sheets are stored here with their original PNG bytes. This set contributes the first eight 202 × 202 grayscale PNGs to the 48-page collection.

| Resource | Motif | Source | Paintable regions |
| --- | --- | --- | --- |
| `line0.png` | Butterfly | Sheet A, top left | 10 |
| `line1.png` | Cat | Sheet A, top right | 9 |
| `line2.png` | Toy locomotive | Sheet A, bottom left | 10 |
| `line3.png` | Cottage | Sheet A, bottom right | 9 |
| `line4.png` | Turtle | Sheet B, top left | 10 required, 1 optional |
| `line5.png` | Flower | Sheet B, top right | 10 |
| `line6.png` | Rocket | Sheet B, bottom left | 8 |
| `line7.png` | Cupcake | Sheet B, bottom right | 8 |

Sheet A's lower crop split is at x=605 to preserve the cottage's left bush. The other quadrants split at x=627 and all split at y=627. ImageMagick trims the whitespace, normalizes ink and paper, fits each motif within 180 × 180 pixels and centers it on the 202 × 202 page. The first run of Sheet A is archived because its train and house had more small regions than the replacement.

The checked-in `ColorRegions` class filled every region, kept the exterior white, supported undo and restored completion from saved colors in a desktop JVM asset check. The colored boards were visually inspected at the 202 × 202 runtime asset size.

## Generation prompts

### Sheet A

Use case: illustration-story. One high contrast square game coloring book atlas, four independent icon drawings on pure white in exactly 2×2 invisible equal square cells, each centered with wide whitespace inside cell on all sides. Created for a child who taps to automatically paint white regions bounded by black. Each black outline must be closed, black smooth thick ink, no thin lines, no shading, no incidental white pockets. Each figure must have 6–10 distinct BIG fully enclosed areas; every area must be approximately larger than one-tenth of its cell width. TOP LEFT a cartoon butterfly with 4 wings with large oval spots, simple unstriped oval abdomen, head and antennae ending in black dots. TOP RIGHT a smiling fat cat with closed body, head, inner ears, two big closed coat patches, broad paws. Draw smile as a black curved line and eyes as dots. Do not draw whiskers, nose outlines or toe details. BOTTOM LEFT a charming simple chunky side-view toy locomotive with exactly two wide simple wheels without hub details, two large boiler sections, cabin, cabin window, chimney and roof. BOTTOM RIGHT a fairy tale cottage with big roof, broad door, two windows with NO PANES or crossbars, two large stylistically simple garden bushes, and a large chimney. No flowers, no door handle or other details. No extra motifs, no text, no border, no separators. Focus on simple inviting preschool art, every region must be easy to tap and no clutter.

### Sheet B

Use case: illustration-story. Produce ONE square, black and pure white preschool coloring-book image atlas arranged as a precise 2×2 grid of four equally sized quadrants. Each quadrant contains exactly one standalone child-friendly motif fully inside its quadrant, centered on its quadrant center and sized to approximately 80% of its quadrant in its largest dimension. The sheet has no lines at the quadrant boundaries, no borders, text, textures, gradients, shading, backgrounds or unrelated motifs. Use a single uniform very dark black smooth round pen outline on pure opaque white, even at line intersections. Draw each motif with about 6 to 12 spacious, visibly separate fillable regions each at least 8% of its quadrant width, sharing closed outlines, absolutely no gaps or dotted lines. Avoid inky large masses; a dot eye is fine. Professional simple charming coloring book artwork for a four-year-old. Preserve generous white gutters between all art. Top left: happy turtle with shell divided into five large sections and four visible rounded feet; top right: cheerful one-petaled flower shape with six individual broad round petals, round center, thick stem and two large leaves; bottom left: chunky toy rocket pointing upward with wide stripe panels, round porthole, two fins and a big rounded exhaust cloud connected to the base; bottom right: fancy cupcake with a large cherry, two broad icing areas and a wrapper divided into four evenly spaced sizeable regions.

### Sheet A first run

Use case: illustration-story. Produce ONE square, black and pure white preschool coloring-book image atlas arranged as a precise 2×2 grid of four equally sized quadrants. Each quadrant contains exactly one standalone child-friendly motif fully inside its quadrant, centered on its quadrant center and sized to approximately 80% of its quadrant in its largest dimension. The sheet has no lines at the quadrant boundaries, no borders, text, textures, gradients, shading, backgrounds or unrelated motifs. Use a single uniform very dark black smooth round pen outline on pure opaque white, even at line intersections. Draw each motif with about 6 to 12 spacious, visibly separate fillable regions each at least 8% of its quadrant width, sharing closed outlines, absolutely no gaps or dotted lines. Avoid inky large masses; a dot eye is fine. Professional simple charming coloring book artwork for a four-year-old. Preserve generous white gutters between all art. Top left: cute butterfly with four rounded wings and a large oval spot inside each wing; top right: cheerful front-facing cat with broad muzzle, inner ears, and three big coat patches; bottom left: toy steam engine in side profile, with three separated broad wheels, rounded boiler, roof, chimney, and one large cab window; bottom right: fairy-tale cottage with large roof, two windows, a rounded door and broad flower bed.

## SHA-256

```text
dfac67d94885a5173494e8866d7a21d632238c27f47660b9c4b835cfc6f9902a  artwork/book/sheet-a.png
639eb16fc0962af783d1b226297014234f77c4249ad700f470ab60e5624b8688  artwork/book/sheet-b.png
188401b2304b074f86a9a1a03e460c1192139777a58ac75242d6ff6e2ad1dde0  artwork/book/sheet-a-first.png
a3a29c0a164376eef6e51bb8e40ec41684229425795f7b4470d211b5fd6b6c28  res/drawable-nodpi/line0.png
d6e38fdf953a5e711d9d8bf67b2fb6c71a9cc2e38d9bcbdf73ca20c095344d30  res/drawable-nodpi/line1.png
e17acd4fc95951b5044f8f01bb197e29def17aa11c25b0cc15675eb9c354f4b4  res/drawable-nodpi/line2.png
eea5f00375d6c9df481fa2f2b7d4e83ba8bef4c84d6d60bf6df7a7fee727a0c5  res/drawable-nodpi/line3.png
8abbb2480a065892da637eaa2487f904db4ae214ffca74df7e5ea2cee4ab3653  res/drawable-nodpi/line4.png
216bb7f81e335cfba314dc16695b1a66291255daf632d4c357a247f58528ee78  res/drawable-nodpi/line5.png
b9b6ac4d93307a502e8a7f5ec576384d2c270aa2a10e7de99b8329291410fab1  res/drawable-nodpi/line6.png
a7f7d580b78787420e4d9f18227fcd1daf64aa157a3493dfd0bbd27aa5c5f624  res/drawable-nodpi/line7.png
```
