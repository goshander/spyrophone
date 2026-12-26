# Dragon flight on the Galaxy Y Duos

Measured on a physical Samsung GT-S6102, Android 2.3.6, using an instrumented QA copy of the flight game during development. The timer covered the flight drawing method up to the HUD. Inter-frame times came from successive draw starts using Android uptime. Each batch contains 80 intervals. These are development measurements, separate from the final APK validation.

| Flight implementation | Frames | Total elapsed | Average rate | Average drawing time | Intervals over 80 ms |
| --- | ---: | ---: | ---: | ---: | ---: |
| Earlier artwork and live scaling | 400 | 16,531 ms | 24.2 fps | 32.15 ms | 1 |
| New poses and pre-sized panoramas | 560 | 18,939 ms | 29.6 fps | 6.73 ms | 0 |

The optimized renderer uses 960 × 320 panoramas, integer scrolling, pre-sized character poses and background loading for the next landscape. The samples are short and the runs use different art. They do not isolate the effect of each individual change.

![Old and refreshed flight captured from the phone](flight-comparison.png)

## Samples

Elapsed milliseconds and accumulated drawing milliseconds for each 80-frame batch, in order

```text
before   3357/2567  3320/2609  3235/2516  3311/2555  3308/2612
after    2727/453   2678/416   2724/444   2700/432   2730/616   2685/790  2695/615
```
