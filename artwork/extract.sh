#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../res/drawable-nodpi
for sheet in rail forest sea magic zoo travel winter garden; do
    cell=627
    slots=4
    if [ "$sheet" = garden ]; then cell=887; slots=2; fi
    for i in 0 1 2 3; do
        if [ "$i" -ge "$slots" ]; then break; fi
        side=$((cell - 18))
        left=$((cell * (i % 2) + 9))
        top=$((cell * (i / 2) + 9))
        magick "puzzles/$sheet.png" -crop "${side}x${side}+$left+$top" +repage -resize 240x240 -strip "PNG24:$dest/pic_$sheet$i.png"
    done
done
magick ../original.png -gravity center -crop 887x887+0+0 +repage -resize 240x240 -strip "PNG24:$dest/pic_dragon.png"
magick ../menu.png -crop 2x2@ +repage -shave 36x0 -crop 696x292+0+47 +repage -resize 136x -strip "$dest/menu%d.png"
magick ../extra.png -crop 980x464+1134+53 +repage -resize 136x -strip "$dest/menu5.png"
magick ../bonus.png -crop 2x1@ +repage -shave 50x0 -crop 986x456+0+53 +repage -resize 136x -scene 6 -strip "$dest/menu%d.png"
