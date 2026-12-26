#!/bin/sh
set -eu
cd "$(dirname "$0")"
output=../../../res/drawable-nodpi
index=12

export_sheet() {
    sheet="$1"
    shift
    for bounds in "$@"; do
        magick "$sheet.png" -crop "$bounds" +repage \
            -channel A -level 6%,100% +channel \
            -filter Mitchell -resize 100x100 -gravity center -background none -extent 108x108 \
            -strip "PNG32:$output/instrument$index.png"
        index=$((index + 1))
    done
}

# individual crops retain the loose striker, cords, bow and thin pipe ends
export_sheet third \
    420x420+51+52 421x389+560+85 287x459+1140+40 \
    450x390+30+580 462x381+514+577 493x320+1020+609
export_sheet fourth \
    326x508+103+4 414x373+537+81 379x470+1103+27 \
    431x492+53+514 415x493+560+510 445x471+1060+526

magick montage \
    "$output/instrument12.png" "$output/instrument13.png" "$output/instrument18.png" "$output/instrument19.png" \
    "$output/instrument14.png" "$output/instrument15.png" "$output/instrument20.png" "$output/instrument21.png" \
    "$output/instrument16.png" "$output/instrument17.png" "$output/instrument22.png" "$output/instrument23.png" \
    -thumbnail 49x49 -tile 4x3 -geometry 49x49+10+10 -background '#fff7e5' -strip preview.png
