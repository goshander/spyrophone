#!/bin/sh
set -eu
cd "$(dirname "$0")"
output=../../res/drawable-nodpi

# each full-bleed puzzle atlas is divided at the exact midpoint
export_puzzles() {
    magick "$1.png" -crop 2x2@ +repage -filter Mitchell -resize 240x240 -strip \
        -scene "$2" "PNG24:$output/pic_rescue%d.png"
}

export_page() {
    magick coloring.png -crop "$2" +repage -background white -flatten \
        -colorspace Gray -level '12%,94%' -trim +repage \
        -filter Lanczos -resize 180x180 -gravity center -background white -extent 202x202 \
        -colorspace Gray -depth 8 -define png:color-type=0 -strip "$output/line$1.png"
}

export_page 36 627x627+0+0
export_page 37 627x627+627+0
export_page 38 627x627+0+627
export_page 39 627x627+627+627
export_puzzles puzzles-a 0
export_puzzles puzzles-b 4
magick rover.png -filter Mitchell -resize 240x240 -strip "PNG24:$output/pic_rescue7.png"
