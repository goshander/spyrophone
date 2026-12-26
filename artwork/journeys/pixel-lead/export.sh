#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi
sprite() {
    magick original.png -crop "$1" +repage -channel A -level 25%,94% +channel -trim +repage \
        -filter Lanczos -resize "$2" -unsharp 0x0.6+0.6+0.02 -channel A -threshold 42% +channel \
        -trim +repage -strip "PNG32:$dest/$3.png"
}
sprite 770x560+240+20 90x rail_lead
sprite 1110x480+88+760 114x rail_coach
