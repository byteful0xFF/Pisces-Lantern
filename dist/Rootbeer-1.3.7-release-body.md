# 🍡 Mochi! 2.0 — app 1.3.7 (38)

App `versionName`: **1.3.7** (`versionCode`: **38**)
Quest 2 (`hollywood`) · kernel `4.19.325-cip132-st16-g78e749c3966f` · CVE-2026-98276

**A 3.3 millisecond stall was poisoning the sweep on some devices. Fixed.**

## The evidence

```
[*] bind retune: bt=26197..3310885ns ts=5677ns base=23359ns step=14ns span=60000ns
```

`bt` max of 3,310,885 ns means one `bind()` took 3.3 ms — a descheduling stall, not a property of the syscall. The retune sizes the sweep from `bt_max - bt_min`, so that single sample pushed the span into its 60 µs clamp and coarsened every step to 14 ns. From attempt 9 onward that device was sweeping a window three times wider than the race with a step four times coarser, for the rest of the run.

## Fixes

- **Statistics are seeded from calibration**, not from the first in-loop sample. Previously, if the very first sample was a stall, the minimum itself was poisoned.
- **Outliers are rejected**: any `bt` sample more than 8× the running minimum is ignored, and `bt_max` is clamped to `4 × bt_min + ts` even if one slips through.
- **Retune repeats** every 2,048 attempts instead of running once at attempt 9, so a device that changes load mid-run re-aims instead of riding a stale sweep.

Expected log on a clean run:

```
[*] bind retune: bt=18906..25260ns ts=5625ns base=16094ns step=2ns span=12000ns
```

A span near 12–20 µs and a step of 2–4 ns is healthy. If you still see `span=60000ns`, the device is stalling hard enough that the race cannot be aimed — that is a thermal or background-load problem, not a tuning one.

## About "one click"

The app is already one tap. What it cannot do is make a nanosecond-scale race land, and that is the remaining failure — `Mochi finished but the root shell did not answer` means the exploit ran and lost, not that the app misfired. This release removes one reason it was losing badly on slower devices; it does not turn a miss into a root.

## Install

```
adb reboot
adb wait-for-device
adb install -r app-release.apk
```

Reboot before the run, then leave it alone for the full window.
