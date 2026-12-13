# 🍡 Mochi! 2.1 — app 1.3.8 (39)

App `versionName`: **1.3.8** (`versionCode`: **39**)
Quest 2 (`hollywood`) · kernel `4.19.325-cip132-st16-g78e749c3966f` · CVE-2026-98276

**The sweep is healthy now. The budget was too small to use it.**

## What the last log says

```
bt=6145..26350ns ts=1770ns base=5260ns step=5ns span=21975ns
```

That is a correct retune: no stall outliers, a 22 µs span, 5 ns steps. Which means it is 4,395 phases wide, and 8,000 attempts is **1.8 passes** over them. Each phase gets about two samples against roughly 20 µs of jitter between `bt_min` and `bt_max` — statistical noise, not a search.

The previous build was tuned for a 60 µs broken sweep; the fixed sweep needs the attempt budget back.

## Changes

| | 1.3.7 | 1.3.8 |
|---|---|---|
| attempts | 8,000 | **40,000** |
| window | 12 min | **25 min** |
| `-x` pressure | 2 | **0** |

- **Budget back to 40,000** — nine passes over a 4,395-phase sweep instead of two.
- **Pressure threads off.** They were built for the preemption theory, and across two releases they have not produced a win. What they do produce is scheduling noise on the exact threads whose timing is being measured. Clean signal first.
- The retune, outlier rejection and calibration seeding from 1.3.7 all stay.

## Honest state

42,000 attempts have now been run on this kernel across releases without a single win, and that is not explained by a broken sweep any more. If 40,000 clean, properly-spread attempts also miss, then the problem is not the parameters — the premise that this race is winnable by timing at this scale needs to be tested directly, with a canary that detects whether `SOCK_RCU_FREE` is ever actually lost, independent of whether root is won. That is the next piece of engineering, and it is more useful than another tuning release.

## Install

```
adb reboot
adb wait-for-device
adb install -r app-release.apk
```

Reboot first, then leave the run alone for its full window — this one takes about twenty minutes.
