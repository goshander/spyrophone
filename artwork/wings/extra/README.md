# Puzzles from the follow-up Super Wings references

The built-in OpenAI ImageGen tool generated [puzzle-extra.png](puzzle-extra.png) on 2026-12-26 UTC. The supplied [Jett](jett.png) and [squad](squad.png) files were both attached directly as character and pose references. The earlier generated [first puzzle sheet](../puzzle-a.png) was the visual style reference. All three inputs and the original output are recorded in [SHA256SUMS](SHA256SUMS). The underlying characters and supplied images belong to their respective rights holders.

## Prompt

> Create one square storyboard for a preschool picture puzzle using both attached user-provided cartoon robots as visual references and the third image as a pixel-art style reference. Four independent perfectly square full-bleed pictures in an exact 2×2 grid, no gutters, words or borders. Top left is the red robot Jett smiling and waving an open hand like the reference, with cherry blossoms and colorful flags at a sunny airfield. Top right is Jett and his reference team flying together over a bright lighthouse bay, cheerful large faces. Bottom left is pink Dizzy and yellow Donnie soaring side by side over lavender fields and an observatory. Bottom right is red Jett and navy-blue Paul flying a birthday parcel over a river with bridges and rooftop balloons. Fine colorful pixel-art finish with subtle shading. Put distinct objects and varied colors in every corner of each square. Match the supplied characters' head shapes, outfits, colors and kind expressions.

## Exports

Crop the 624×624 square inside each actual atlas cell, then resize to 240×240 and strip metadata with ImageMagick 7. Save as opaque PNG24.

| Output | Subject | Crop |
| --- | --- | --- |
| `pic_wings8.png` | Jett waves at the cherry-blossom airfield | `624x624+2+2` |
| `pic_wings9.png` | The team flies over the lighthouse bay | `624x624+628+2` |
| `pic_wings10.png` | Dizzy and Donnie fly above lavender | `624x624+2+628` |
| `pic_wings11.png` | Jett and Paul deliver a birthday parcel over the river | `624x624+628+628` |

The [240×240 previews](puzzle-preview.png) were visually inspected for poses, faces, scene boundaries, and placement landmarks. All 25 pieces in each 5×5 grid contained visible luminance variation. The [two new coloring sheets](traced/README.md) were traced from the supplied images.
