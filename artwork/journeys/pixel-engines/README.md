# Pixel-art railway visitors

OpenAI ImageGen produced the six left-facing trains in [engines.png](engines.png), preserved byte for byte as a 1536 × 1024 RGBA atlas. The [exact prompt](prompt.txt) was sent to the built-in tool with transparent background enabled. The character artwork supplied by the user establishes appearance. It does not establish an open license for the franchise designs.

## References

The tool received these images in order:

1. [Earlier visitor atlas](../friends/engines.png) for the lineup, cell order and body details
2. [Titipo character guide](character-reference.png) for Diesel, Sing Sing and Fix, rendered from the first page of the user-supplied `Паровозик-Титипо.pdf` (SHA-256 `7a0b9a0f5387c9f09a94e212101b900a205ec61110b43d0083a787bf5c0aaf83`)
3. [Railway reference](../../rail/reference.png) for franchise proportions

## Runtime export

Each crop comes from the bounds of one connected engine at 70% alpha, with components smaller than 25 source pixels ignored when measuring the bounds. Export thresholds alpha at 70%, resizes proportionally to fit 70 × 44 with a point filter, trims empty margins and stores a true RGBA PNG. No sprites are flipped. The runtime can bottom-align each sprite on the back rail.

| Runtime file | Character | Source crop | Export |
| --- | --- | --- | --- |
| `railfriend0.png` | Diesel | `519x307+142+32` | 70 × 41 |
| `railfriend1.png` | Loco | `552x318+853+21` | 70 × 40 |
| `railfriend2.png` | Fix | `504x301+157+361` | 70 × 42 |
| `railfriend3.png` | Sing Sing | `581x262+829+401` | 70 × 32 |
| `railfriend4.png` | Genie | `526x296+141+708` | 70 × 39 |
| `railfriend5.png` | Eric | `573x291+829+713` | 70 × 36 |

Fix's orange beacon is centered at `(29, 10)`, measured from the exported sprite's top-left corner. [Runtime preview](runtime.png) composites the sprites at their native sizes on game scenery from the spring and night routes at the same back-rail elevation as gameplay. [SHA-256 checksums](SHA256SUMS) cover sources and outputs.
