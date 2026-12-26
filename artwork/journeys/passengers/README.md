# Titipo passenger sprites

Generated with the built-in OpenAI ImageGen tool on 2026-12-26. The original sheets are retained at their full resolution, including the first sheet B output with a pale background. The generation reference was a contact strip of the three existing sprites `train1.png` through `train3.png`, enlarged with Lanczos. The second pass used sheet B directly to extract a transparent background.

## Generation prompts

### Sheet A

> Use case: stylized-concept. A production game sprite sheet of distinct full-body baby animal passengers for a preschool railway game. Reference image defines the larger head, tiny round body, expressive glossy dark eyes, smiling cheek shapes and charming travel gear. Match the color richness, round outlines and cozy illustrated children's storybook rendering, with crisp rendering and clear proportions. Each character stands upright with feet, leans very slightly to their right, looks towards the viewer with open eyes and a cheerful smile, and is centered on its own cell. Match the reference relative head scale: very large head, eyes and nose close to the upper third, with face not obscured by clothes, bags, arms or props. Fun saturated colors, small bodies and little travel accessories, uncluttered shapes. Equal-height characters occupy 76% of each cell height with wide transparent gutter, arms and luggage fully inside each cell. Only isolated whole animals, no ground, no shadow beneath the feet, no framing, no labels, no swatches, no text. Fully alpha transparent background. Exactly four individual animals in a 2×2 square atlas of equal cells. Upper left a black and white panda cub with neat mint green travel satchel; upper right a russet fox cub with cream cheeks and a teal backpack; lower left a golden tan puppy with soft floppy dark brown ears and a raspberry roller suitcase; lower right a light lavender elephant calf with broad ears, curved short trunk and a mustard yellow backpack.

### Sheet B

> Use case: stylized-concept. A production game sprite sheet of distinct full-body baby animal passengers for a preschool railway game. Reference image defines the larger head, tiny round body, expressive glossy dark eyes, smiling cheek shapes and charming travel gear. Match the color richness, round outlines and cozy illustrated children's storybook rendering, with crisp rendering and clear proportions. Each character stands upright with feet, leans very slightly to their right, looks towards the viewer with open eyes and a cheerful smile, and is centered on its own cell. Match the reference relative head scale: very large head, eyes and nose close to the upper third, with face not obscured by clothes, bags, arms or props. Fun saturated colors, small bodies and little travel accessories, uncluttered shapes. Equal-height characters occupy 76% of each cell height with wide transparent gutter, arms and luggage fully inside each cell. Only isolated whole animals, no ground, no shadow beneath the feet, no framing, no labels, no swatches, no text. Fully alpha transparent background. Exactly two individual animals arranged in a horizontal 2×1 wide atlas of equal square cells. Left cell a cinnamon and cream hedgehog with a rounded crown of chestnut spines, warm face and a blue travel satchel. Right cell a silver-gray koala with round fluffy ears, oval black nose and a red travel backpack.

### Sheet B alpha extraction

> Use case: background-extraction. Edit the attached two-character generated reference only by replacing the pale white background and any shadow under their feet with fully transparent alpha. Keep both original characters exactly as drawn, their position, all hairs and spines, colors, clothes, soft textures and pose. The left animal is a warm brown hedgehog with a blue bag, and the right animal is a gray koala with a red backpack. Preserve both whole bodies and the large gap between them. The finished PNG must be genuine transparent alpha around every object, with no rectangular pale backdrop and no ground.

## Export

The ImageMagick 7 alpha mask uses a 42% threshold, eight-connected components that merge regions below 100 pixels into the surrounding area, and a one-pixel disk dilation. Multiply this mask by the generated alpha to remove stray matte specks and retain the generated edges. Crop each cell, trim the transparent perimeter, resize proportionally within 70×78 using Lanczos, add a 1-pixel transparent border and save as PNG32.

The face rectangles below use runtime PNG coordinates in x, y, width, height order. The window preview fits each rectangle proportionally inside a 20×12-pixel box at (13,12), (40,12) or (67,12) on the 100×39 carriage. The other preview shows the full-body sprites at up to 60px height. Both were inspected at native size.

| Output | Passenger | Sheet source crop | Output size | Face |
| --- | --- | --- | --- | --- |
| `train4.png` | Panda | A, `627x627+0+0` | 52×80 | (10,12,41,27) |
| `train5.png` | Fox | A, `627x627+627+0` | 62×80 | (18,17,43,23) |
| `train6.png` | Puppy | A, `627x627+0+627` | 63×80 | (14,13,42,26) |
| `train7.png` | Elephant | A, `627x627+627+627` | 72×78 | (20,10,43,26) |
| `train8.png` | Hedgehog | B alpha extraction, `887x887+0+0` | 58×80 | (17,14,40,25) |
| `train9.png` | Koala | B alpha extraction, `887x887+887+0` | 66×80 | (17,12,41,26) |

[SHA256SUMS](SHA256SUMS) records the source sprites, original sheets, and all six runtime exports.
