# Titipo wheels and waving passengers

OpenAI ImageGen produced [four steel wheel designs](wheels.png) from the [existing train](train-reference.png) and [nine waving paws](paws.png) from the [boarding characters](passenger-reference.png). The prompts are in [wheels.txt](wheels.txt) and [paws.txt](paws.txt)

Run `sh export.sh` with ImageMagick 7 to rebuild the three runtime strips. The top-left wheel keeps its rim, axle and outside transparency while the interior crossbar rotates clockwise in 32 steps. The engine uses 13 × 13 cells and its carriage uses 11 × 11 cells. The app picks each angle from the distance traveled, with a different starting angle for each wheel. One cycle spans 36 pixels of track. The passing trains use separate small wheel assemblies

The paw strip has nine 8 × 9 cells in the same order as the boarding animals. The game clips the greeting and gentle head motion to each window. One passenger waves per encounter, based on the oncoming train's position. No animation clock needs to be restored after leaving the game

[SHA256SUMS](SHA256SUMS) covers the original sheets, prompt files, references, export script and Android sprites
