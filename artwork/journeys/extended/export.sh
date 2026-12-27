#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi
panel() {
    # narrow joins at the landmarks, broader ones on the open grass
    magick "base$1.png" -background black -gravity NorthWest -extent 1368x276 \
        \( "next$1.png" -filter Lanczos -resize "$((1368-$3))x$2!" -extent "$((1368-$3))x276" \
            \( -size "$((1368-$3))x276" xc:black -colorspace Gray -fx "max(0,min(1,(i+$3-$4+6*sin(0.06*j))/(12+58*min(1,max(0,(j-93)/50))+20*max(0,1-j/50))+0.5))" \) \
            -alpha off -compose CopyOpacity -composite \) \
        -compose Over -geometry "+$3+0" -composite -depth 8 -strip "PNG24:$dest/scene$1.png"
}
panel 0 276 606 655
panel 1 291 574 665
panel 2 279 609 681
panel 3 297 578 642
panel 4 281 538 662
