#!/bin/sh
set -eu
cd "$(dirname "$0")"
output=../../res/drawable-nodpi
index=0
export_sheet() {
    local sheet="$1"
    shift
    for bounds in "$@"; do
        magick "$sheet.png" -crop "$bounds" +repage -alpha set \
            -channel RGBA -fuzz 8% -fill none -draw 'color 0,0 floodfill' +channel +fuzz \
            -filter Mitchell -resize 100x100 -gravity center -background none -extent 108x108 \
            -strip "PNG32:$output/instrument$index.png"
        index=$((index + 1))
    done
}

# individual crops preserve loose accessories and fine tips
export_sheet first \
    426x409+60+77 416x474+561+33 358x491+1088+16 \
    375x388+72+582 472x307+525+584 454x413+1046+560
export_sheet second \
    355x447+71+39 349x480+595+15 414x372+1065+74 \
    474x345+15+616 451x490+517+517 506x377+1021+573
magick menu.png -filter Lanczos -resize '113x40!' -strip "PNG24:$output/card_music.png"
