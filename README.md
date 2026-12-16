# Sukkiri Launcher

![Sukkiri Launcher: minimal launcher](store/graphics/out/og.png)

A minimal, lightweight Android launcher under 100 KB: a 90 KB APK, low RAM use, no ads, no analytics, no internet permission.

Website: [sukkirilauncher.com](https://sukkirilauncher.com) · Download: [latest release](https://github.com/dracu-lah/sukkirilauncher/releases/latest)

## Screenshots

<p>
  <img src="docs/screenshots/home.png" alt="Sukkiri home screen" width="240">
  <img src="docs/screenshots/apps.png" alt="Sukkiri app list" width="240">
  <img src="docs/screenshots/menu.png" alt="Sukkiri home menu" width="240">
  <img src="docs/screenshots/settings.png" alt="Sukkiri settings" width="240">
</p>

Version 1.0.0. Independent, not affiliated with any other launcher (see [NOTICE](NOTICE)).

## Features

- Plain black home screen: clock, date, year and day progress, battery, phone shortcut.
- All-apps list with search and an A-Z index.
- Hidden apps (behind biometrics), renamed apps, chosen home apps.
- Light, dark or system theme with accent colours; icon pack support.
- Double-tap to lock the screen, swipe down for notifications.
- Plain Java on framework APIs only, about 80 KB, no Gradle, no third-party libraries.

Requires Android 5.0 (API 21) or newer. Targets Android 16 (API 36).

## Build

Needs a JDK (17 or newer) and an Android SDK with `build-tools;36.0.0` (or newer) and
`platforms;android-36`. `ANDROID_SDK_ROOT` defaults to `~/Android/Sdk`.

```sh
app/build.sh        # writes app/build/sukkiri.apk, signed with a local debug key
app/build-aab.sh    # writes app/build-aab/sukkiri.aab (Play bundle; needs bundletool, fetched to ~/.cache)
```

The version comes from [VERSION](VERSION). To sign with your own key set `SUKKIRI_KEYSTORE`,
`SUKKIRI_KS_PASS` and `SUKKIRI_KS_ALIAS` (and optionally `SUKKIRI_KEY_PASS`). See
[CONTRIBUTING.md](CONTRIBUTING.md) for releases.

## Privacy

Sukkiri collects and shares no data and has no internet permission. Settings stay on your device.
Read the [privacy policy](site/privacy.html).

## Support

Bugs and ideas: [GitHub Issues](https://github.com/dracu-lah/sukkirilauncher/issues). Security: [SECURITY.md](SECURITY.md).

## Licence

GPL-3.0-or-later. See [LICENSE](LICENSE), [COPYRIGHT](COPYRIGHT) and
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). New source files start with [HEADER.txt](HEADER.txt).

---

[sukkirilauncher.com](https://sukkirilauncher.com) · [GitHub](https://github.com/dracu-lah/sukkirilauncher)
