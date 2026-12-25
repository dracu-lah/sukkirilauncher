# Changelog

## Unreleased

- Home: with a large font, "Use Sukkiri as home" no longer overlaps the charging text.

## 1.0.6 - 2026-12-25

- Hidden apps: tap an app to open it.
- App list: rows fade out at the top and bottom; spacing and search field adjusted to match.
- App list: the A to Z bar is centred, and the letters bow out around your finger with the current letter in a bubble.
- App list: the scroll to top button also shows on short lists, and glides up smoothly.
- Home: a slimmer phone icon in the phone button.
- Theme: your own background and text color, with a hex field and sliders. Text that would be hard to read is changed to black or white.
- Theme: show your wallpaper behind Home and the app list.
- Settings: themed icons, in the colors of your theme.

## 1.0.5 - 2026-12-24

- App menu: Uninstall no longer shows for system apps, or where a device policy blocks uninstalling.
- App menu: uninstalling a work profile app now targets the work copy, not the personal one.
- Home: the phone button is now a solid circle with the phone cut out of it. It is hidden on devices without a dialer.
- Home key closes an open menu.
- Search ignores accents and lists names starting with your text first.
- App list: Sukkiri no longer lists itself.
- App names update right away after you change the system language.
- Android 5: fixed a crash when opening an app from a list and when opening the Theme page.
- Renamed apps: the list updates right after a rename or removal.
- Work profile: apps installed while you were away from the home screen now show up.
- Updated apps get their new icon. Screen time of a personal app no longer shows on its work copy.
- Settings no longer shows two Back bars when Bottom bar is on.
- Icon pack page shows Default as selected after the chosen pack is removed.

## 1.0.4 - 2026-12-17

- App list: the A to Z letter bar sits lower, so it is easier to reach.
- App list: less empty space after the last app.
- Settings: a Set as default launcher button.
- Search: opening the only matching app by itself is now off by default (Settings, Auto-open single result).
- Hidden apps always ask for your fingerprint or screen lock; the option to turn this off is gone.

## 1.0.3 - 2026-12-17

- Smaller APK: about 4 KB less than 1.0.2 (signed with APK signature schemes v1 and v2 only). Same app, no feature changes.

## 1.0.2 - 2026-12-16

- Double-tap to lock keeps fingerprint unlock working on Android 9 and newer. It uses an optional accessibility service that you turn on yourself. It reads nothing from your screen.
- Play build: lock uses the accessibility service only, no device admin. On Android 8 and older, or with Advanced Protection on, double tap does not lock in the Play build.
- Smoother animations (the screens are drawn by the GPU).
- App list: a button to scroll back to the top.
- Home: a dim line "Use Sukkiri as home" shows while Sukkiri is not your default home app.
- Faster start.
- Smaller APK: 91,980 B in 1.0.1, now under 100 KB.
- The app list follows installs, updates and removals right away, and paused apps show dim.

## 1.0.1 - 2026-12-16

- New app icon: soft white kanji over clouds.
- Opening an app uses the system open animation.
- Pressing Home from an app keeps you on the app drawer.
- Package id is now com.sukkirilauncher (the Play Store id). Install this as a new app; uninstall 1.0.0 afterwards.

## 1.0.0 - 2026-12-16

First stable release.

- Black home screen with clock, date, year and day progress, battery and phone shortcut.
- All-apps list with search and an A-Z index.
- Hidden apps behind biometrics, renamed apps and chosen home apps.
- Light, dark or system theme with accent colours and icon pack support.
- Double-tap to lock the screen, swipe down for notifications.
- Per-app screen time (optional, shown only on device).
- No ads, no analytics, no internet permission.
