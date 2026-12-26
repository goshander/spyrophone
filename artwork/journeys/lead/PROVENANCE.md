# Titipo railway sprites

Generated with the built-in OpenAI ImageGen tool on 2026-12-26. The original PNGs are kept in this directory outside the APK. The reference was supplied by the user. The Titipo character and source stills belong to their respective rights holders. No open license is claimed for them.

ImageGen received two resized reference images. The first is a 900-pixel-wide preview of [the user-supplied railway still](../../rail/reference.png), SHA-256 `19bd13aaf2a23edd2933b6a0a13a84ec035e4ba85dcea159475362eeeafb0662`. The second is a contact sheet of pages 1–4 from the supplied `Паровозик-Титипо.pdf`, SHA-256 `7a0b9a0f5387c9f09a94e212101b900a205ec61110b43d0083a787bf5c0aaf83`. The sheet was made using Poppler at a 500-pixel longest edge per page with no content edits.

## Prompts

### engine

> Use case: stylized-concept. Create one isolated preschool railway game sprite, Titipo the red and white passenger train engine from the attached user-supplied reference, the red smiling character in the center of the big lineup and the red train in the top left picture on PDF page two. Face points RIGHT, about 30 degrees towards the camera from a true side view, so both his face and left side are apparent. Very compact lead unit, about 1.25 times as wide as tall. Use rounded rectangular red roof with tiny center light, gleaming deep blue broad single windshield, red V band, two large circular eyes on the white face below windshield, little shiny nose and an open friendly smile, smooth silver lower bumper, cream sides with red accents, small black wheels. Align two visible side wheels on a horizontal baseline touching bottom of the object. Full-color polished smooth 3D CGI kids cartoon, bright and cheerful, smooth antialiasing and round forms, recognizable when scaled to just 74 pixels wide. Simple clean side details. Only locomotive, no attached cars, no tracks, no railway ties, no floor, no shadow below the wheels, no letters, no watermark. Genuine transparent background outside locomotive with wide empty margins. No pixel art, no 8-bit style.

### carriage

> Use case: stylized-concept. Create an isolated sprite of ONE compact red-and-white railroad passenger carriage from the attached user-supplied Titipo cartoon reference, genuine transparent background. Perfectly flat orthographic left side profile with both ends fully visible and exactly horizontal roof and floor. Compact aspect ratio about 2.15:1. Solid rounded glossy bright red roof, cream body and red lower siding. Exactly THREE equal, very large light pastel pale-blue empty windows for animal faces to be composited at runtime. Straight horizontal glazing row, equally spaced rectangular windows with gently rounded corners, no central dividing bars, no drawings, no people, no reflections inside the windows. Tiny side dark wheels aligned on the same baseline. Cheerful, polished, rounded smooth 3D animation like the user picture, sized for a preschool mobile game. Clear, broad clean shapes, smooth antialiasing, no pixel art. No locomotive, no tracks, no rails, no floor, no drop shadow, no typography or watermark. Center the full carriage, generous transparent margins.

### station

> Use case: stylized-concept. Create one isolated 3D CGI scene prop for a preschool railway game, a small cozy blue-and-cream railway station with a bright red tiled gable roof, a round analog clock under the front gable, and a short low platform. Front-facing with very slight 3/4 depth, playful chunky rounded forms, soft midday light, smooth antialiasing and warm preschool cartoon design consistent with the supplied Titipo reference. Overall wide compact form roughly 1.4x as wide as high, readable at a width of 132 px. Keep just the station and its small integrated rectangular platform, flat baseline. No background, no cast shadow outside silhouette, no lettering, signage, numbers, people, railway vehicles or tracks. Genuine transparent PNG around the full station, generous margins. No pixel art.

## Runtime exports

The ImageMagick 7 exports preserve the generated alpha on the sprite body. To drop disconnected matte specks, the export multiplies generated alpha by a mask derived from the source alpha at a 42% threshold, with 8-connected regions under 100 pixels merged into the surrounding region and a 1-pixel disk dilation. It then trims the transparent perimeter and uses Lanczos resampling with unchanged aspect ratio. Engine, carriage and station were constrained to 74×64, 100×51 and 132×100 respectively. All three PNGs have transparency and were inspected at native size.

Coordinates below are in runtime PNG pixels with the top-left at (0, 0). Glass rectangles give exclusive right and bottom bounds. For rectangular portrait clipping, stay two pixels inside the horizontal glass edges and one pixel inside the vertical edges to avoid the rounded corners.

| Export | Size | Registration |
| --- | --- | --- |
| `express.png` | 74×53 | Wheel hubs (10,48) and (35,48). Far wheel silhouette (61,51). Contact row 52 |
| `carriage.png` | 100×39 | Glass rectangles (11,11,35,25), (38,11,62,25) and (65,11,89,25). Wheel hubs (14,36), (26,36), (74,36) and (86,36). Contact row 38 |
| `depot.png` | 132×81 | Platform baseline at row 80 |
