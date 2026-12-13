# 🍡 Mochi! 1.8 — app 1.3.5 (36)

App `versionName`: **1.3.5** (`versionCode`: **36**)
Quest 2 (`hollywood`) · kernel `4.19.325-cip132-st16-g78e749c3966f` · CVE-2026-98276

**1.3.4 shipped a payload Android refused to load. This is that, fixed.**

## What broke

```
error: "./mochi": executable's TLS segment is underaligned:
alignment is 8 (skew 0), needs to be at least 64 for ARM64 Bionic
```

The exploit was rebuilt on a host whose clang defaults to **emulated TLS** for this target, so the binary came out with `PT_TLS p_align = 8`. Bionic requires at least 64 on arm64 and aborts before `main` ever runs. The original payload had 64; the rebuild lost it.

## The fix

- Builds now pass `-fno-emulated-tls`, restoring a real TLS segment.
- A 64-byte aligned thread-local is kept in both sources so the segment alignment cannot silently regress again.
- Verified in the shipped binaries:

```
mochi         PT_TLS align=64   463176 bytes   sha256 688ef861…20672cb
mochi_magisk  PT_TLS align=64   460680 bytes   sha256 3bc9a893…ea4f200
```

Same four-way AES-256-GCM sealing as 1.3.4, same R8 build, same `-x 2` racer. Nothing about the exploit changed — only the thing that stopped it loading.

## Install

```
adb reboot
adb wait-for-device
adb install -r app-release.apk
```

Reboot first; a parked parent from 1.3.4's failed preflight is harmless but a fresh boot keeps the fd and slab state clean.

## Note

This one is a loader fix, not a root. The race is still the experiment from 1.3.3 — 2 ns window, preemption racers — and it still has not landed.
