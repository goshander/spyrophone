#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../res/drawable-nodpi
magick train.png -filter Lanczos -resize 126x -strip "PNG24:$dest/card_train.png"
magick dragon.png -filter Lanczos -resize '90x46^' -gravity East -extent 90x46 -strip "PNG24:$dest/card_spyro.png"
magick mascot.png -filter Lanczos -resize 288x288 -alpha set \
    \( -size 288x288 xc:none -fill white -draw 'roundrectangle 1,1 286,286 51,51' \) \
    -compose DstIn -composite -compose Over -fill none -stroke '#ffcf68' -strokewidth 5 \
    -draw 'roundrectangle 4,4 283,283 49,49' -resize 72x72 -strip "PNG32:$dest/mascot.png"
