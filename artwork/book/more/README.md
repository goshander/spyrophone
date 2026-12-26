# Additional coloring pages

The built-in OpenAI ImageGen tool generated six sheets on 2026-12-26. Each sheet retains its original PNG bytes and has a matching text file with its exact prompt. The 24 new 202 × 202 grayscale pages follow the original eight. The earlier pages keep their asset bytes, page numbers, and saved colors.

The pages begin with broad beginner shapes and add more intricate subjects. The new art has 4 to 20 required regions per page. Regions under 100 pixels that are large enough to tap can still be painted, and completion leaves them optional.

## Export and registration

Apply the source crop, flatten on white, convert to grayscale and normalize ink and paper with ImageMagick 7 using `-level '12%,94%'`. Trim the surrounding whitespace, fit the motif proportionally within 180 × 180 pixels with Lanczos, and center it on an opaque white 202 × 202 page. Save as 8-bit grayscale PNG with metadata stripped. The crop rectangles use the actual motif bounds and a small source margin.

| Output | Subject | Sheet | Crop | Required / paintable |
| --- | --- | --- | --- | --- |
| `line8.png` | Rainbow | 0 | `613x497+7+76` | 6 / 6 |
| `line9.png` | Ladybug | 0 | `565x603+658+12` | 7 / 13 |
| `line10.png` | Fish | 0 | `616x555+4+677` | 6 / 6 |
| `line11.png` | Strawberry | 0 | `542x615+669+639` | 6 / 6 |
| `line12.png` | Bear | 1 | `610x556+11+72` | 6 / 6 |
| `line13.png` | Sailboat | 1 | `602x642+631+9` | 7 / 7 |
| `line14.png` | Beach ball | 1 | `559x562+23+677` | 7 / 7 |
| `line15.png` | Wrapped candy | 1 | `626x388+616+776` | 6 / 6 |
| `line16.png` | Snail | 2 | `573x550+21+44` | 4 / 4 |
| `line17.png` | Airplane | 2 | `618x509+621+66` | 10 / 10 |
| `line18.png` | Sun | 2 | `584x584+21+642` | 9 / 9 |
| `line19.png` | Ice cream | 2 | `468x598+696+638` | 9 / 12 |
| `line20.png` | Penguin | 3 | `568x609+29+17` | 19 / 23 |
| `line21.png` | Bus | 3 | `627x496+620+90` | 12 / 12 |
| `line22.png` | Frog | 3 | `598x594+9+655` | 5 / 5 |
| `line23.png` | Fruit basket | 3 | `601x601+622+636` | 20 / 24 |
| `line24.png` | Castle | 4 | `554x602+36+14` | 10 / 30 |
| `line25.png` | Hot-air balloon | 4 | `493x610+692+12` | 16 / 18 |
| `line26.png` | Owl | 4 | `595x600+13+650` | 10 / 10 |
| `line27.png` | Tractor | 4 | `626x565+622+685` | 16 / 18 |
| `line28.png` | Unicorn | 5 | `547x604+72+8` | 20 / 24 |
| `line29.png` | Dinosaur | 5 | `573x586+651+17` | 15 / 23 |
| `line30.png` | Mushroom house | 5 | `601x591+17+652` | 15 / 16 |
| `line31.png` | Robot | 5 | `593x619+641+625` | 20 / 24 |

The 24 blank and colored previews were visually checked at native size. The desktop JVM used the game's fill implementation to examine the region bounds and undo every fill and recolor on each new page. [SHA256SUMS](SHA256SUMS) records the source PNGs, prompt files, and runtime pages.
