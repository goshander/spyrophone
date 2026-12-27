#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi

# keep the light on the rim and hub fixed while the steel crossbar turns
set -- wheels.png -crop 485x496+83+70 +repage -resize '156x156!' -write mpr:master +delete \
    -size 156x156 xc:black -fill white -draw 'circle 77.5,77.5 136,77.5' \
    -fill black -draw 'circle 77.5,77.5 90.5,77.5' -write mpr:mask +delete
frame=0
while [ "$frame" -lt 32 ]; do
    angle=$(awk -v i="$frame" 'BEGIN {print 360 * i / 32}')
    set -- "$@" '(' mpr:master '(' mpr:master -virtual-pixel transparent -distort SRT "$angle" ')' \
        mpr:mask -compose Over -composite mpr:master -compose CopyAlpha -composite ')'
    frame=$((frame + 1))
done
for size in 13 11; do
    magick "$@" -filter Lanczos -resize "${size}x${size}!" -unsharp 0x0.6+0.9+0 \
        +append -strip "PNG32:$dest/rail_wheel$size.png"
done

set --
for bounds in 270x292+114+116 272x291+491+116 272x292+867+116 \
              280x300+108+477 285x299+482+478 280x300+866+477 \
              299x308+100+848 281x304+485+848 295x302+858+848; do
    set -- "$@" '(' paws.png -crop "$bounds" +repage -channel A -level 42%,89% +channel \
        -filter Lanczos -resize '8x9!' -unsharp 0x0.6+0.9+0 ')'
done
magick "$@" +append -strip "PNG32:$dest/rail_paws.png"
