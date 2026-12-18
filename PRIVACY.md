# DeX Here privacy notice

DeX Here is an independent community project. It is not an official Samsung app and is not affiliated with Samsung Electronics.

## What the app accesses

- The optional accessibility service is limited by Android to the Settings app. It reads visible Settings text to recognize the Wireless debugging pairing dialog. When that dialog is open, it uses its temporary IP address, port, and six-digit code to pair the tablet with its own Wireless debugging service. It does not press controls or inspect other apps.
- The pairing code is used in memory for the pairing attempt. It is not written to app storage, diagnostics, or sent to the developer. The ADB identity created after pairing is stored in app-private storage encrypted with a key protected by Android Keystore.
- The app uses Android Wireless debugging to start its local DeX service and operate the DeX display. This requires the user to enable Developer options, Wireless debugging, and the accessibility service. No computer or cloud account is needed for normal operation.
- The app may post a notification while DeX is active so the session can be stopped. It requests notification permission on Android versions that require it.

## Network and sharing

DeX Here uses Android's network APIs for the tablet's own Wireless debugging connection. It does not send pairing data, app usage, or diagnostics to the developer and contains no analytics or advertising SDK. The GitHub, GitHub Sponsors, and PayPal pages in Settings open only when the user taps them; those sites then apply their own privacy policies.

## Removing access and data

Turn off the DeX Here accessibility service in Android Settings and remove DeX Here from Wireless debugging's paired devices list to revoke those capabilities. Clearing DeX Here's app data or uninstalling the app removes its stored ADB identity.

## Contact and source

Developer: Alexandre Santos (`@sans-script`)

- Source: <https://github.com/sans-script/dex-script>
- Profile: <https://github.com/sans-script>
- Sponsorship: <https://github.com/sponsors/sans-script>
