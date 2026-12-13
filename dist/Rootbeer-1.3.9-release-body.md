# 🍡 Mochi! 2.2 — app 1.3.9 (40)

App `versionName`: **1.3.9** (`versionCode`: **40**)
Quest 2 (`hollywood`) · kernel `4.19.325-cip132-st16-g78e749c3966f` · CVE-2026-98276

**A canary build. One run now tells us whether the race is alive or dead.**

## Why

Nine releases of tuning, ~98,000 attempts, zero wins. The target is verified correct — `__sk_free` at `0xffffff8008d40618` tests bit 24 and calls `__sk_destruct` when it is clear, so losing `SOCK_RCU_FREE` really does free immediately. The sweep is verified healthy. What has never been measured is whether the lost update happens **at all**.

This build measures it.

## How

`-y` replaces the tasklet payload. Instead of `commit_creds(init_cred)`, the fake socket's tasklet points at `panic` (offset `0xf98d24` from `_text` in this kernel). If the race ever fires — if `SOCK_RCU_FREE` is lost and the freed socket is reclaimed — the enqueue path calls `panic` and the headset reboots.

That is the signal. Not "root", not "maybe":

- **Headset panics during a canary run** → the primitive is real, and the remaining work is the payload and timing, not the bug.
- **Full 40,000-attempt run, no panic** → the lost update never happens on this kernel with this race. The exploit is structurally dead and tuning it further is pointless.

## Run it

The app installs the binary at `/data/local/tmp/mochi/mochi`. From a desktop:

```
adb reboot
adb wait-for-device
adb shell /data/local/tmp/mochi/mochi -b 52371960023100150 -y -a 40000 -n 512 -f 1023 \
    -l /data/local/tmp/mochi_canary.log
```

Expect `[*] canary mode: a lost SOCK_RCU_FREE panics the headset; no root payload is planted`.

A panic is a normal outcome here, not a failure. Reboot afterwards.

## Meanwhile: the alternative primitive is dead too

I checked `CVE-2026-98432` (ipv4 `ireq_opt`) in this kernel before planning a second exploit. `inet_sock_destruct` at `0xffffff8008e41b0c` already calls `kfree_call_rcu` — the fix is present in the 4.19 build. That route is closed on Quest 2, so there is no second bug waiting behind this one.

## Install

```
adb reboot
adb wait-for-device
adb install -r app-release.apk
```

Normal mode is unchanged: the app still runs the race with the root payload. `-y` is a command-line switch for the canary, not the default.
