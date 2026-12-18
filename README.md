# DeX Here

DeX Here is an independent community Android app that restores a Classic DeX desktop on compatible Galaxy tablets. It runs on the tablet itself; a computer is not part of normal setup or operation.

**DeX Here is not an official Samsung app and is not affiliated with or endorsed by Samsung Electronics.** Samsung DeX is a Samsung trademark.

## Requirements

- A compatible Samsung Galaxy tablet with Android 14 (API 34) or later and arm64.
- Developer options and Wireless debugging enabled.
- Optional DeX Here accessibility service, used only to read the pairing code and address in Android Settings while the user is pairing.

The app pairs with the tablet's own Wireless debugging service, then starts the DeX display locally. See [PRIVACY.md](PRIVACY.md) for the accessibility and key-storage details.

## Install

Download the latest development APK from [GitHub Actions](https://github.com/sans-script/DexHere/actions) and sideload it on the tablet. Development APKs are signed with the repository's public test key so they can be updated between CI runs. Do not treat that key as a production signing identity.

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
