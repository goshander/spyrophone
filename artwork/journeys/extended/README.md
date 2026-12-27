# Extended railway landscapes

For Android release 3.2, OpenAI ImageGen created five right-hand continuations `next0.png` through `next4.png` from the corresponding `base0.png` through `base4.png` references. The prompts and source mapping are preserved in `prompts.json`. The themes are spring, autumn, starry night, winter and coast

`export.sh` resizes each continuation and blends it over its base with a position-dependent join, producing the 1368 by 276 `scene0.png` through `scene4.png` images in `res/drawable-nodpi`. The main scenery travels 1128 pixels. The source panels remain outside the APK

`SHA256SUMS` records the base panels, generated continuations, prompts and export script. All listed hashes passed `shasum -a 256 -c SHA256SUMS`
