# Dragon flight artwork

The current dragon is an ImageGen adaptation of the [supplied design reference](spyro/reference.png). The [raised](spyro/flight-up.png) and [lowered](spyro/flight-down.png) source poses provide the torso. Six separate [wing designs](spyro/wing-atlas.png) are attached at the shoulders. The [export script](spyro/export.sh) composites them into [ten 88 × 64 transparent PNG frames](spyro/poses.png). The head and eye stay registered across the cycle. The supplied reference itself is outside the runtime resources.

The three 720 × 240 source panoramas in [sources](sources/) are pre-sized to 960 × 320 during [asset export](export-skies.sh). The first and last columns match. The game scrolls these bitmaps in whole pixels, avoiding a full-screen scale on every frame. See the [morning](day/PROVENANCE.md) and [night](night/PROVENANCE.md) records for original generation details and [Samsung performance measurements](../../evidence/performance.md).

## Earlier launcher mascot and sunset source

The original four 80 × 80 poses are [archived](../archive/flight/). The following generation notes record the earlier art direction and the sunset landscape.

## Generation prompts

### dragon-sheet.png

> Use case: game-assets. Create a clean 2x2 sprite sheet on TRUE transparent background (no lettering, no floor, no borders, no shadows). The supplied image is a CHARACTER REFERENCE only. The main character is this exact original lavender baby dragon: mint branched antlers, teal striped scarf, cream belly, dark purple neck scales, blush, dark blue eyes, purple framed pink wings, cute friendly face. Four side-on sprites of that same dragon flying to the RIGHT, compact horizontal body, head eyes looking right, tail pointing left. Classic detailed 16-bit pixel art, clear dark contour with crisp shading and visually clustered pixels, readable at 80 pixels. All quadrants are equal and populated, with generous transparent gutters around each pose so no sprite touches another. Draw top-left full wings UP, top-right wings at middle heights going down, bottom-left wings fully DOWN, bottom-right wings halfway open going up. Use precisely identical head position, eye, mint antlers, scarf knot, body shape, color, size, face, tail and orientation in all four sprites; animate only the wings. All quadrants must be side view with nearly identical head/body geometry and anchor, so they can be composited into an animation. Complete dragon silhouette in each quadrant. No elements except the four sprites.

### sky-original.png

> Use case: game-assets. Side-scrolling 2D game background. Create a richly polished landscape-format 3:1 ultra-wide continuous rolling fantasy panorama with a magical calm sunset over floating castle islands, in crisp 16-bit pixel art. Reference image is style and palette only. Lavender clouds, candy-colored turrets, tiny warm golden windows, tiny white waterfall draping down an island, rounded edges and charming silhouette. Keep islands and any detailed layers condensed to bottom QUARTER of canvas and give the center 60% of the screen over entirely to very softly varied sky with quiet muted medium indigo and dusty sunset gradient, so little bright objects and a lavender baby dragon in a game will remain easily visible. Upper edge has subtle cloud brushwork in medium indigo shades, never black. Render at full bleed, keep far left and right sky colors identical and with neither island nor cloud clipped by either edge, to enable a seamless horizontal loop. Ground must not read as touching a bottom edge. No characters, jewels, bright stars, gems, interface, lettering, borders or text. Horizontal panoramic presentation, 3:1 aspect ratio preferred; if narrower, keep everything important within the middle 60% of the image height and leave vertical margins to crop.

## SHA-256

Prompt hashes use the exact UTF-8 prompt text without a trailing newline.

```text
92cd1ff74e7cd559e3c5932ef8c5a7da29ceaf91bfc25b4b9b4f2a29197dbbb7  ../../original.png
a81567e7a1c188a9e4d08314b134775195a6d86986fdb2d178c385262ba3bd17  dragon-sheet.png
a2a08acb7b2fb737ea8626d0772173e74b3aa3f9cf138d975e5590f32c1afd60  sky-original.png
a9c65a7d3706b42ebb996c510b3a9200e76445486c11bbbc316c26769beba91d  dragon-sheet.png prompt
23b87479deef4fd9da4177c610bfb9de4a9d4b73531cc1f77b3b1b4500139c93  sky-original.png prompt
```
