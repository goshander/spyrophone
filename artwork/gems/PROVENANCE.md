# Crystal memory sprites

The built-in OpenAI ImageGen tool generated the original transparent 1448×1086 sheet [magic.png](magic.png) on 2026-12-26. [magic.txt](magic.txt) preserves the exact prompt. The four earlier crystals remain unchanged.

## Export

The ImageMagick 7 alpha mask uses a 42% threshold, 8-connected components with regions below 100 pixels merged into the surrounding region, and a 1-pixel disk dilation. Multiply this mask by the generated alpha to remove stray matte specks while keeping the original antialiased edge. The twelve crop rectangles follow the actual jewel silhouettes, in sheet order from top left. Trim each crop by alpha, resize proportionally within 78×78 with Lanczos, and center on a transparent 90×90 canvas as PNG32.

| Output | Shape | Source crop |
| --- | --- | --- |
| `gem4.png` | Purple crescent | `279x306+76+45` |
| `gem5.png` | Orange triangle | `311x269+406+58` |
| `gem6.png` | Turquoise teardrop | `234x321+784+37` |
| `gem7.png` | Pink flower | `323x312+1086+39` |
| `gem8.png` | Gold sun | `332x333+33+377` |
| `gem9.png` | Red octagon | `286x283+408+404` |
| `gem10.png` | Blue snowflake | `311x344+745+373` |
| `gem11.png` | Green clover | `300x322+1099+395` |
| `gem12.png` | Violet butterfly | `362x283+24+753` |
| `gem13.png` | Blue square | `269x267+426+757` |
| `gem14.png` | Amber lightning bolt | `241x319+777+739` |
| `gem15.png` | Pink crown | `346x266+1076+758` |

Verified all sixteen crystals together at 44×44 against the game's dark purple background. The image and prompt originals and twelve runtime exports are recorded in [SHA256SUMS](SHA256SUMS).
