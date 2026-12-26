# Railway visitors

These 12 transparent Android runtime sprites depict the characters and rolling stock from the supplied Titipo references. OpenAI ImageGen produced the two source atlases. Their original bytes are preserved as `engines.png` and `wagons.png`. The user-provided artwork establishes character appearance and does not establish an open license for the franchise designs.

## Inputs

- User-supplied `Паровозик-Титипо.pdf`, SHA-256 `7a0b9a0f5387c9f09a94e212101b900a205ec61110b43d0083a787bf5c0aaf83`. Rendered pages 1–3 via `pdftoppm -r 45 -png` and appended them horizontally for the ImageGen reference. Combined input SHA-256 `981a5e676240e23cd522a84ac59ce4f58bd6d69af7756b887b31c8051e7bdfb6`
- [Existing CGI railway reference](../../rail/reference.png), SHA-256 `19bd13aaf2a23edd2933b6a0a13a84ec035e4ba85dcea159475362eeeafb0662`. Resized with ImageMagick `-thumbnail 600x400` for the ImageGen style reference. Thumbnail SHA-256 `5f5649c6cd18f775ee8ea77b44753bbe22fc3dfd1d52867c10c5091707d21e83`

## Built-in ImageGen prompts

Both calls passed the combined album image first, the CGI style thumbnail second, and `transparent_background: true`.

### Engines

> Create a production sprite atlas as one image, 2 columns and 3 rows, landscape format. Six individual isolated railway vehicles with broad horizontal silhouettes, equally sized grid cells, clear generous empty gaps on all sides of every silhouette. True transparent background (no checkerboard, no floor, no shadow, no track, no outlines around cells, no labels). Every vehicle heads LEFT. Camera at axle height in shallow front-left three-quarter projection, 80 percent visible side length, face visible, all wheels parallel to a horizontal baseline. A train body approximately 1.65 times as wide as tall for engines, rail wagons wider. Smooth high-quality CGI preschool railway cartoon style with rounded sculpted shapes, painted metal, sharp antialiased edges, bright colors, subtly shaded volumes and large readable face features, for sprites scaled down to 56 x 36 pixels. No pixel art, no writing or letters, no excessive detailing, no environment. The attached user-provided artwork is the appearance reference. Upper left Diesel, the cheerful green freight diesel with flat end, round yellow headlamp above two upper cab windows, dark roof and graphite plow. Upper right Loco, cheerful yellow freight engine with angular charcoal roof, orange beacon and graphite base. Middle left Fix, square yellow railway service crane with short yellow boom on top pointing left and a black and yellow chevron buffer. Middle right Sing Sing, sleek bullet-nose warm-white express locomotive with rounded pale pink silver face, gray tinted windshield and thin red stripe. Lower left Genie, pink passenger railcar with round white smile panel, huge curved dark windshield and vivid pink top and sill. Lower right Eric, blue and gray passenger locomotive with squarish large charcoal windshield, friendly white face, thick blue body and dark wheels. Each cell has one complete engine without a trailing car.

### Steam and wagons

> Create a production sprite atlas as one image, 2 columns and 3 rows, landscape format. Six individual isolated railway vehicles with broad horizontal silhouettes, equally sized grid cells, clear generous empty gaps on all sides of every silhouette. True transparent background (no checkerboard, no floor, no shadow, no track, no outlines around cells, no labels). Every vehicle heads LEFT. Camera at axle height in shallow front-left three-quarter projection, 80 percent visible side length, face visible, all wheels parallel to a horizontal baseline. A train body approximately 1.65 times as wide as tall for engines, rail wagons wider. Smooth high-quality CGI preschool railway cartoon style with rounded sculpted shapes, painted metal, sharp antialiased edges, bright colors, subtly shaded volumes and large readable face features, for sprites scaled down to 56 x 36 pixels. No pixel art, no writing or letters, no excessive detailing, no environment. The attached user-provided artwork is the appearance reference. Upper left Steam, friendly black vintage steam engine with easily readable round nose, compact top chimney, silver eyes and dark red underframe; match the provided reference. Upper right one passenger coach with light cream body, sky blue lining, four broad dark windows and two wheelsets, no face. Middle left Lift, the little cheerful bright yellow forklift with tall dark mast and short silver forks pointing left, riding on a single low separate dark railway flat platform with two black train wheels. Middle right one low grey railway flatcar with three golden-brown stacked shipping boxes and black wheels. Lower left one gray tanker wagon with light silver horizontal cylindrical tank, dark green saddle, dark wheels and red end accents. Lower right one flatcar carrying a stack of three brown felled logs with bright circular log ends held in low dark cradles. All wagons have visible black train wheels on the same baseline. The grey boxes flatcar, silver tanker, logs flatcar and passenger coach have no faces.

## Runtime export

Both original sheets are 1536 × 1024 RGBA. The columns begin at x = 0 and x = 768. Engines use y = 0, 345 and 680, and the second sheet uses y = 0, 365 and 700. For each 768-pixel-wide cell, remap only the alpha channel with ImageMagick `-channel A -level 45%,96% +channel` to remove faint floating alpha fragments. Trim transparency, resize proportionally with the Mitchell filter and `-resize '56x36>'`, trim again, and save as RGBA PNG. There is no horizontal mirroring or geometric stretching.

[Runtime contact sheet](runtime.png) displays every sprite at actual PNG size over green. The visible front and far wheels can differ in elevation by a few pixels because of the shallow three-quarter view. Bottom-align each sprite to the rail. The approximate contact x coordinates below are the centers of the visible dark wheel or wheel cluster at the lowest row with alpha greater than 170. They are 0-based, measured from the left edge of the exported sprite, and are not wheel pivots.

| Sprite | Vehicle | Width × height | Contact x |
| --- | --- | --- | --- |
| 0 | Diesel | 56 × 34 | 14, 24 |
| 1 | Loco | 56 × 33 | 10, 19, 22, 29 |
| 2 | Fix | 53 × 36 | 12, 24, 30 |
| 3 | Sing Sing | 56 × 26 | 10, 22, 28 |
| 4 | Genie | 56 × 33 | 10, 24 |
| 5 | Eric | 56 × 30 | 8, 22 |
| 6 | Steam | 50 × 36 | 24, 34 |
| 7 | Passenger coach | 56 × 27 | 16, 45 |
| 8 | Lift on a railway platform | 51 × 36 | 19, 40 |
| 9 | Boxes flatcar | 56 × 27 | 16, 44 |
| 10 | Tank car | 56 × 28 | 16, 44 |
| 11 | Logs flatcar | 56 × 23 | 16, 45 |

[SHA-256 checksums](SHA256SUMS) cover both original sheets, the runtime sprites, and the contact sheet.
