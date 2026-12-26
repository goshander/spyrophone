# Original rescue puppies

OpenAI ImageGen produced the original rescue-puppy art. Source PNGs and exact prompts are archived together. The dogs, props and settings were developed for Spyrophone. The water-rescue scenes draw on general descriptions of rescue-dog training and water safety. [American Kennel Club](https://www.akc.org/expert-advice/news/this-newfoundland-is-training-to-be-a-dog-lifeguard/) · [CCSAR](https://www.ccsar.org/water.html)

- [Rescue by the water and in the mountains](puzzles-a.png) and [prompt](puzzles-a.txt)
- [Rescue in the orchard, river, jungle and desert](puzzles-b.png) and [prompt](puzzles-b.txt)
- [Coloring book atlas](coloring.png) and [prompt](coloring.txt)
- [Refined all-terrain rover scene](rover.png) and [edit prompt](rover.txt)

The built-in image tool received resized style references from the [forest puzzles](../puzzles/forest.png) and the [existing coloring book](../book/more/page0.png). The edit used the isolated lower-right scene from the second puzzle sheet.

## Export and verification

Run `sh artwork/rescue/export.sh` from the repository root with ImageMagick installed. The two puzzle sheets are divided at the horizontal and vertical midpoints and each square is resized to 240 × 240 pixels. The single rover edit replaces the exported fourth square from the second atlas. Each coloring page is cropped from one atlas quadrant, normalized to white paper and grayscale ink, fitted within 180 × 180 pixels and centered in a white 202 × 202 tile.

| Asset | Scene |
| --- | --- |
| `pic_rescue0.png` | Puppy in a rescue boat with a ring and ducks |
| `pic_rescue1.png` | Puppy and lighthouse |
| `pic_rescue2.png` | Puppy with a rescue sled and rabbit |
| `pic_rescue3.png` | Mountain hiker with a backpack |
| `pic_rescue4.png` | Spotted puppy helping a kitten in an orchard |
| `pic_rescue5.png` | Puppy finding a duckling in the riverside reeds |
| `pic_rescue6.png` | Puppy helping a parrot in the jungle |
| `pic_rescue7.png` | Puppy on an all-terrain adventure |
| `line36.png` | Rescue boat, 27 paintable regions |
| `line37.png` | Lighthouse, 18 paintable regions |
| `line38.png` | Backpack and rescue sled, 26 paintable regions |
| `line39.png` | Puppy and kitten, 25 paintable regions |

The [240-pixel puzzle contact sheet](puzzle-preview.png) and [202-pixel coloring contact sheet](coloring-preview.png) show the runtime art. All puzzles have visible landmarks in every quadrant and varied local colors in the 5 × 5 pieces. A desktop JVM applied the game’s `ColorRegions` to each finished coloring PNG, covered every paintable region, and checked that recoloring, saved-state restoration and full undo preserved the black lines and white exterior margins. [SHA-256 checksums](SHA256SUMS) cover originals, prompts, exports and previews.
