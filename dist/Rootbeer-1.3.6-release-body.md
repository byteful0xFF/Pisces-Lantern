# 🍡 Mochi! 1.9 — app 1.3.6 (37)

App `versionName`: **1.3.6** (`versionCode`: **37**)
Quest 2 (`hollywood`) · kernel `4.19.325-cip132-st16-g78e749c3966f` · CVE-2026-98276

**Two failure paths that were producing errors instead of answers.**

## 1. Retrying without a reboot could corrupt the boot

A failed plant parks the exploit parent on purpose — it holds a zombie whose stale timer is only erased when that zombie is released. The Quest 3 path already refused a second run in the same boot; the Quest 2 path did not. A user who tapped Retry after a failed attempt started a second race while the first forged cred was still pinned.

Now the app checks `pidof mochi` before staging and refuses with the reason and the fix (reboot, reconnect, retry) instead of racing twice.

## 2. The loader rejection gave no guidance

`TLS segment is underaligned: alignment is 8, needs 64 for ARM64 Bionic` is what 1.3.4 produced, and all anyone saw was "preflight failed". That specific message is now recognised and explained in the error card: the APK carries a stale payload, install 1.3.5 or newer.

## Unchanged

Payloads, sealing, R8 and the `-x 2` racer are identical to 1.3.5. This release is the failure handling around them.

## Install

```
adb reboot
adb wait-for-device
adb install -r app-release.apk
```

Reboot before the first run, then leave a run alone for its full window before deciding anything.
