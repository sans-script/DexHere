<p align="center"><img src="assets/screenshot-home.png" width="640" alt="DeX Here home screen, ready to pair"></p>

# DeX Here

[![build](https://github.com/sans-script/DexHere/actions/workflows/android.yml/badge.svg)](https://github.com/sans-script/DexHere/actions/workflows/android.yml)
[![Download APK](https://img.shields.io/badge/download-APK-4CD964)](https://github.com/sans-script/DexHere/releases/download/android-dev/dexhere.apk)
[![Sponsor on GitHub](https://img.shields.io/badge/sponsor-GitHub-ea4aaa)](https://github.com/sponsors/sans-script)
[![Donate via PayPal](https://img.shields.io/badge/donate-PayPal-00457C)](https://www.paypal.com/donate/?business=santos.alexandre.me%40gmail.com)

DeX Here is an independent community Android app that restores a **Classic DeX desktop** on
compatible Galaxy tablets. It runs on the tablet itself; a computer is not part of normal setup
or operation.

**DeX Here is not an official Samsung app and is not affiliated with or endorsed by Samsung Electronics.** Samsung DeX is a Samsung trademark.

## One-tap pairing

Turn on Developer options and Wireless debugging once, enable the optional accessibility
service, and DeX Here takes it from there: it reads the temporary pairing code and address off
Android's own Wireless debugging dialog, pairs itself, and starts the DeX desktop. No computer,
no typing a code in by hand.

<p align="center"><img src="assets/screenshot-settings.png" width="640" alt="DeX Here settings screen: one tap pairing and wireless debugging"></p>

## Requirements

- A compatible Samsung Galaxy tablet with Android 14 (API 34) or later and arm64.
- Developer options and Wireless debugging enabled.
- Optional DeX Here accessibility service, used only to read the pairing code and address in Android Settings while the user is pairing.

The app pairs with the tablet's own Wireless debugging service, then starts the DeX display locally. See [PRIVACY.md](PRIVACY.md) for the accessibility and key-storage details.

## Install

Download the latest build — **[dexhere.apk](https://github.com/sans-script/DexHere/releases/download/android-dev/dexhere.apk)** ([sha256](https://github.com/sans-script/DexHere/releases/download/android-dev/dexhere.apk.sha256)) — and sideload it on the tablet. That link always points at the newest build from `main`; past builds are listed on the [releases page](https://github.com/sans-script/DexHere/releases). Development APKs are signed with the repository's public test key so they can be updated between CI runs. Do not treat that key as a production signing identity.

## Build

```sh
cd android
gradle testDebugUnitTest lintDebug assembleDebug
```

GitHub Actions runs unit tests, lint and debug/release builds. A signed production APK is built only when the maintainer configures the private release keystore secrets in the repository.

## About

Maintained by [Alexandre Santos (@sans-script)](https://github.com/sans-script).

- [Sponsor on GitHub](https://github.com/sponsors/sans-script)
- [Donate with PayPal](https://www.paypal.com/donate/?business=santos.alexandre.me%40gmail.com)
- Current version: **0.1.0**
