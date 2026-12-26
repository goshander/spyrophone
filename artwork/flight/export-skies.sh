#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../res/drawable-nodpi
for sky in sky day_sky night_sky; do
    magick "sources/$sky.png" -filter Mitchell -resize 960x320 \
      \( +clone -crop 1x320+0+0 +repage \) -gravity East -compose Copy -composite -strip "PNG24:$dest/$sky.png"
done
