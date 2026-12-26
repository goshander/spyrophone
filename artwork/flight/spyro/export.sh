#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi
scratch=$(mktemp -d)
trap 'find "$scratch" -depth -delete' EXIT
for pose in up down; do
    magick "flight-$pose.png" -crop 1408x880+176+4 +repage -channel A -level 5%,98% +channel -background none -gravity NorthWest -extent 1408x1024 -strip "PNG32:$scratch/$pose.png"
done
# retain the hips and tail from the raised pose and the clean back from the lower pose
magick -size 1408x1024 xc:black -fill white -draw 'polygon 0,0 1408,0 1408,460 1000,460 936,515 779,515 755,545 704,556 652,537 618,513 538,507 400,507 0,480' "$scratch/mask.png"
magick "$scratch/up.png" \( "$scratch/mask.png" -negate -morphology Dilate Diamond:2 -alpha copy \) -compose DstIn -composite "$scratch/hips.png"
magick "$scratch/down.png" \( "$scratch/mask.png" -alpha copy \) -compose DstIn -composite "$scratch/back.png"
magick "$scratch/hips.png" "$scratch/back.png" -compose Over -composite "$scratch/body.png"
# pivot each original generated wing at its shoulder and place the far wing behind the torso
pose() {
    frame=$1 crop=$2 cx=$3 cy=$4 scale=$5 turn=$6 far=$7 reverse=$8
    magick wing-atlas.png -crop "$crop" +repage -channel A -level 30%,92% +channel "$scratch/wing.png"
    magick "$scratch/wing.png" -virtual-pixel transparent -define distort:viewport=1408x1024+0+0 \
        -distort SRT "$cx,$cy $scale $turn 716,527" +repage "$scratch/near.png"
    magick "$scratch/wing.png" -virtual-pixel transparent -define distort:viewport=1408x1024+0+0 \
        -distort SRT "$cx,$cy $far $reverse 815,541" +repage -modulate 87,105 "$scratch/far.png"
    magick "$scratch/far.png" "$scratch/body.png" -compose Over -composite "$scratch/near.png" -composite \
        -filter Lanczos -resize 88x64 -strip "PNG32:$dest/spyro$frame.png"
}
pose 0 640x460+0+0 544 340 1.14 14 0.86 50
pose 1 640x460+0+0 544 340 1.21 6 0.88 36
pose 2 640x460+0+0 544 340 1.23 -5 0.89 27
pose 3 658x460+644+0 569 343 1.14 6 0.85 35
pose 4 640x220+0+470 560 132 1.15 7 0.85 20
pose 5 658x220+644+470 578 133 1.12 -2 0.85 -20
pose 6 640x470+0+738 560 83 1.08 6 0.85 -18
pose 7 640x470+0+738 560 83 1.05 -8 0.85 -24
pose 8 658x470+644+738 557 68 1.03 -4 0.8 -27
pose 9 658x470+644+738 557 68 0.98 -11 0.8 -32
magick montage "$dest"/spyro[0-9].png -tile 5x2 -background '#726fbb' -geometry +2+2 poses.png
