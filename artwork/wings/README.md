# Super Wings puzzles and coloring pages

The built-in OpenAI ImageGen tool generated these sheets on 2026-12-26 using eight character references from a privately supplied Super Wings album. The reference images are identified by their [original names and SHA-256 digests](album-references.txt) and the subject table below. Original PNGs are kept here outside the APK. The underlying Super Wings characters and album images belong to their respective rights holders.

Each prompt received a 2×2 contact strip of the four listed character images in order. The puzzle style reference was [forest.png](../puzzles/forest.png) resized to 420×420. The coloring style reference was an equal-sized montage of `line20.png`, `line23.png`, `line26.png`, and `line28.png`.

## Generation prompts

### puzzle-a

> Use case: illustration-story. Produce ONE square 2×2 puzzle atlas with four independent full-bleed perfectly square scenes. All quadrants precisely meet halfway across and halfway down with no gutter, border, divider or overlap. Image 1 is the user-supplied Super Wings album character reference. Use the same character identity per corresponding quadrant, including the face, vehicle form, colors, wings and accessories. Draw a new scene for each of those four real album characters, with no additional robots. Image 2 is the aesthetic reference for puzzle readability and rich handcrafted colorful children's-game pixel art. Fine detailed 16-bit pixel art with crisp clean outlines, luminous saturation, tiny pixel clusters, lots of distinctive foreground and background details, readable expressive large faces. A single hero fills roughly 65% of its scene and looks towards the viewer. Keep recognizable eyes and entire face away from scene crop boundaries. Distinct local scenery, colors and useful visual clues fill every corner for a four-year-old's 2×2 to 5×5 puzzle. Tight busy compositions with no flat blank quadrant. No captions, text, logo or watermark. Top left: red and white Jett carries a red parcel towards a sunny lighthouse above sparkling blue waves. Top right: pink and white Dizzy under both of her helicopter rotors, helps untangle colorful festival bunting among peach rooftops and turquoise pennants. Bottom left: yellow-orange Donnie in his blue-accented body, at a mountain repair hangar with a teal toolkit and a little yellow bridge. Bottom right: dark blue and yellow Jerome turns joyfully in an emerald park air show, surrounded by decorative ribbons and yellow flowers.

### puzzle-b

> Use case: illustration-story. Produce ONE square 2×2 puzzle atlas with four independent full-bleed perfectly square scenes. All quadrants precisely meet halfway across and halfway down with no gutter, border, divider or overlap. Image 1 is the user-supplied Super Wings album character reference. Use the same character identity per corresponding quadrant, including the face, vehicle form, colors, wings and accessories. Draw a new scene for each of those four real album characters, with no additional robots. Image 2 is the aesthetic reference for puzzle readability and rich handcrafted colorful children's-game pixel art. Fine detailed 16-bit pixel art with crisp clean outlines, luminous saturation, tiny pixel clusters, lots of distinctive foreground and background details, readable expressive large faces. A single hero fills roughly 65% of its scene and looks towards the viewer. Keep recognizable eyes and entire face away from scene crop boundaries. Distinct local scenery, colors and useful visual clues fill every corner for a four-year-old's 2×2 to 5×5 puzzle. Tight busy compositions with no flat blank quadrant. No captions, text, logo or watermark. Top left: silver-blue airplane robot Paul with blue brows and red/blue roof lights guides a bright parade of lanterns across a rainy cobbled square at dusk. Top right: luminous green airplane robot Mira raises a rescued beach ball on a tropical coral island with palms, white sand, fish and a pink shell. Bottom left: striped cream-and-brown Bello takes an illustrated forest wildlife trail, with a turquoise waterfall, a little deer and fern-lined stones; Bello is the only robot. Bottom right: orange vintage biplane Albert with silver propeller and round goggles takes a cheerful sunset farm delivery with big sunflowers, golden barns and coral clouds.

### book

> Use case: illustration-story. Reference image 1 contains the user-supplied Super Wings characters in the intended order. Reference image 2 shows the desired preschool fillable coloring-book style. Create a 2×2 square atlas of exactly four standalone character coloring drawings and no other design elements. Top left Jett, round-faced original red airplane robot with horizontal jet wings, big front windshield eyes and parcel at side. Top right Dizzy, original round-faced pink helicopter robot with mast, big wide rotor and rescue backpack. Bottom left Donnie, the original round yellow-orange airplane robot, cap-like windshield brow, wide wings and simple toolbox. Bottom right Mira, round original bright green character with splash fins and cockpit face. Preserve the character faces and visible anatomy from each supplied reference, produce new clearly recognizable round full-body poses. Adapt each to simplified preschool coloring line art with just 7–15 large enclosed white regions, thick black clean rounded lines and large interiors, absolutely no open gaps where areas meet black outlines, draw eyes as black dots with a curved black mouth, no hatch, shading, color, gray fill or gradient. Pure white paper. Center one complete motif within each square, leave 7% white margin around every motif and all projections, avoid touching the edges or separators. No typography, letters, panels or decorative motifs.

## Export

Puzzle crops use 624×624 square regions with about a two-pixel margin at the measured atlas seam. ImageMagick 7 resizes each square to opaque 240×240 PNG24 and strips metadata. The coloring pages use individually measured ink bounds with a small margin. Flatten onto white, convert to grayscale, normalize the ink and paper with `-level '12%,94%'`, trim white, resize proportionally within 180×180 with Lanczos, and center on opaque white 202×202 PNG grayscale.

| Output | Subject | Album image | Sheet | Crop | Required / paintable |
| --- | --- | --- | --- | --- | --- |
| `pic_wings0.png` | Jett at the lighthouse | 000 | puzzle-a | `624x624+2+0` | |
| `pic_wings1.png` | Dizzy at the festival | 002 | puzzle-a | `624x624+628+0` | |
| `pic_wings2.png` | Donnie at the repair hangar | 004 | puzzle-a | `624x624+2+627` | |
| `pic_wings3.png` | Jerome at the park air show | 006 | puzzle-a | `624x624+628+627` | |
| `pic_wings4.png` | Paul at the lantern parade | 008 | puzzle-b | `624x624+2+2` | |
| `pic_wings5.png` | Mira at the beach | 010 | puzzle-b | `624x624+628+2` | |
| `pic_wings6.png` | Bello by the forest waterfall | 012 | puzzle-b | `624x624+2+628` | |
| `pic_wings7.png` | Albert at the golden farm | 014 | puzzle-b | `624x624+628+628` | |
| `line32.png` | Jett | 000 | book | `554x561+29+45` | 22 / 31 |
| `line33.png` | Dizzy | 002 | book | `527x588+680+23` | 28 / 32 |
| `line34.png` | Donnie | 004 | book | `568x572+33+660` | 28 / 38 |
| `line35.png` | Mira | 010 | book | `586x573+642+662` | 21 / 24 |

The [puzzles](puzzle-preview.png) and the [blank and filled coloring pages](book-preview.png) were visually inspected at their actual asset sizes. The coloring region counts use the same 100-pixel required-region threshold as the app. A desktop JVM used the game's fill logic to fill and recolor every region, check that the background and ink stayed intact, restore the saved drawing pixel for pixel, and undo to a blank page. [SHA256SUMS](SHA256SUMS) lists the original generated art and runtime exports.
