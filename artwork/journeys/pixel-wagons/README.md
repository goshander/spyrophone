# Oncoming railway stock

The six transparent sprites depict Steam, a passenger coach, Lift on a rail platform, a crate wagon, a tanker and a log wagon. OpenAI ImageGen produced `atlas-original.png` using the supplied Titipo reference material. The exact prompt and SHA-256 checksums are adjacent

The privately supplied character PDF (SHA-256 `7a0b9a0f5387c9f09a94e212101b900a205ec61110b43d0083a787bf5c0aaf83`) provides Lift's shape and colors. Its rendered reference is archived in [pixel-engines](../pixel-engines/character-reference.png). `artwork/rail/reference.png` supplies the main train style and `artwork/journeys/friends/wagons.png` supplies the six vehicle identities and layout

Each vehicle was cropped at its 50% alpha bounds and sampled with nearest-neighbor filtering to preserve square clusters. Pixels below 50% alpha were cleared to remove faint fringes. The originals are preserved with their generated alpha. Run-time sizes and atlas crop boxes use pixel coordinates measured from the top left

| Resource | Vehicle | PNG size | Atlas crop |
| --- | --- | --- | --- |
| `railfriend6` | Steam | 51 × 44 | `446x387+45+100` |
| `coach-v3.png` | Archived version 3 passenger coach, superseded by [four matched coaches](../passing-coaches/) | 60 × 39 | `486x315+521+172` |
| `railfriend8` | Lift | 53 × 44 | `432x359+1050+129` |
| `railfriend9` | Crate wagon | 62 × 38 | `462x286+30+612` |
| `railfriend10` | Tanker | 62 × 38 | `468x288+526+610` |
| `railfriend11` | Log wagon | 63 × 34 | `475x256+1032+642` |

Steam's chimney exhaust origin is `(15, 0)` in the run-time PNG. The wheels reach the bottom row in every vehicle

`scenery-preview.png` shows native-size sprites over the spring and night scenery with their wheels aligned to the rear-track baseline at y = 98 in each panel. The crop and silhouette were reviewed at native size and at 3× nearest-neighbor magnification
