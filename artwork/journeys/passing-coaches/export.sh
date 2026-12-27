#!/bin/sh
set -eu
cd "$(dirname "$0")"
dest=../../../res/drawable-nodpi
coach() {
    magick coaches.png -crop "$2" +repage -channel A -threshold 65% +channel \
        -filter Point -resize "70x$3!" -strip "PNG32:$dest/railfriend$1.png"
}
coach 12 708x353+30+112 30
coach 13 707x351+797+114 36
coach 7 709x355+30+602 34
coach 14 712x362+795+595 36
set --
for bounds in 354x344+48+71 386x344+433+70 378x308+846+107 \
              383x323+35+487 377x353+439+455 370x344+848+466 \
              378x337+35+876 363x333+442+882 423x347+811+865; do
    set -- "$@" '(' riders.png -crop "$bounds" +repage -filter Lanczos -resize '10x9!' -unsharp 0x0.6+1+0 ')'
done
magick "$@" +append -strip "PNG32:$dest/rail_riders.png"
magick smile.png -write mpr:sheet +delete \
    \( mpr:sheet -crop 353x132+267+179 +repage -resize 12x5! \) \
    \( mpr:sheet -crop 390x142+1136+179 +repage -resize 14x6! \) \
    \( mpr:sheet -crop 398x188+250+588 +repage -resize 16x7! \) \
    \( mpr:sheet -crop 454x242+1104+557 +repage -resize 18x9! \) \
    -background none -gravity Center -extent 18x9 +append -strip "PNG32:$dest/rail_smile.png"
