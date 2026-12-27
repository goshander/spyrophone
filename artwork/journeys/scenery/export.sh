#!/bin/sh
set -eu
cd "$(dirname "$0")"
for route in 0 1 2 3 4; do
    magick "scene$route-original.png" -filter Lanczos -resize 720x \
        \( -clone 0 -crop 720x126+0+0 +repage \) \
        \( -clone 0 -crop 720x114+0+126 +repage -resize 720x150! \) \
        -delete 0 -append -depth 8 -strip "PNG24:../extended/base$route.png"
done
sh ../extended/export.sh
