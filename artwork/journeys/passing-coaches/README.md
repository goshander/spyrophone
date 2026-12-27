# Passing coaches, riders and smile

For Android release 3.2, OpenAI ImageGen produced `coaches.png`, `riders.png` and `smile.png`. Their prompts are preserved in the matching text files. The coach prompt refers to the train reference and an in-game phone screenshot. `engine-reference.png` and `../pixel-engines/runtime.png` preserve train references. The rider prompt uses the passenger preview `../passengers/preview-60.png` for mood, and the smile uses the generated lead train `../../../res/drawable-nodpi/rail_lead.png` as reference

`export.sh` crops the four coaches into `railfriend12.png`, `railfriend13.png`, `railfriend7.png` and `railfriend14.png`, thresholds alpha and resizes with point sampling. It crops nine riders into a horizontal `rail_riders.png` atlas and four mouth poses into `rail_smile.png`. The original sheets remain here outside the APK

`SHA256SUMS` records the source sheets, prompts, reference files, export script and packaged outputs. All listed hashes passed `shasum -a 256 -c SHA256SUMS`
