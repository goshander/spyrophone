#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi
station() {
    magick depots-original.png -crop "$2" +repage -channel A -level 18%,92% +channel \
        -filter Lanczos -resize 132x82 -strip "PNG32:$dest/depot$1.png"
}
station 1 677x393+112+23
station 2 692x416+984+0
station 3 697x423+98+446
station 4 719x438+971+432
magick bridge-original.png -crop 1723x402+92+272 +repage -filter Lanczos -resize 108x -strip "PNG32:$dest/viaduct.png"
