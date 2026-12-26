#!/bin/sh
set -eu
cd "$(dirname "$0")"
output=../../res/drawable-nodpi
index=0
export_sheet() {
    local sheet="$1"
    shift
    for bounds in "$@"; do
        magick "$sheet.png" -crop "$bounds" +repage \
            -fuzz 10% -fill '#fff7e5' -draw 'color 0,0 floodfill' +fuzz \
            -filter Mitchell -resize 84x84 -gravity center -background '#fff7e5' -extent 108x108 \
            \( -size 108x108 xc:black -fill white -draw 'roundrectangle 0,0 107,107 13,13' \) \
            -alpha off -compose CopyOpacity -composite -strip "PNG32:$output/pair$index.png"
        index=$((index + 1))
    done
}

# individual crops include a four-pixel border around the outer artwork
export_sheet food \
    247x275+40+33 244x285+357+23 251x274+664+32 271x247+964+55 \
    260x226+29+377 249x281+343+341 276x275+644+344 275x243+956+370 \
    281x215+26+689 170x284+382+645 264x236+644+671 257x282+968+648 \
    223x295+47+948 282x238+325+983 179x293+683+951 268x253+954+971
export_sheet toys \
    287x227+16+80 253x281+346+38 292x203+637+96 279x255+957+63 \
    222x281+51+348 295x226+317+386 289x253+636+363 297x243+948+365 \
    239x242+37+683 266x295+324+644 266x212+639+689 291x264+947+654 \
    233x240+33+979 263x263+330+960 248x275+654+955 300x222+933+989
export_sheet wildlife \
    275x242+28+48 269x236+336+58 269x221+644+67 287x259+946+47 \
    273x266+25+347 293x235+324+371 250x273+654+343 298x206+941+384 \
    282x244+21+662 287x226+326+672 296x197+628+697 282x239+948+665 \
    262x270+30+957 262x272+325+955 329x233+610+984 274x251+954+973
