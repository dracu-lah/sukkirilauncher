# Data safety answers

| Question | Answer |
|---|---|
| Does the app collect or share any required user data types? | No |
| Is all user data encrypted in transit? | Not applicable (no data leaves the device; the app has no INTERNET permission) |
| Can users request data deletion? | Not applicable; no data is collected. Settings and hidden-app lists are stored locally and removed on uninstall or clear storage. |
| Data types collected | None (location, personal info, financial, health, messages, photos, audio, files, contacts, calendar, app activity, web history, device IDs: all No) |
| Data types shared | None |
| Third-party SDKs | None |
| Ads | No |
| Security practices | Data is not collected; biometric check uses the system prompt and the app never receives biometric data |
| Notes | App list and screen time are read on device only and never transmitted. Declare this in the privacy policy. |

## Permissions declared (default build)

| Permission | Purpose | Declaration |
|---|---|---|
| PACKAGE_USAGE_STATS | On-device screen time | Usage access declaration |
| USE_BIOMETRIC | Unlock hidden apps | None |
| REQUEST_DELETE_PACKAGES | Uninstall from launcher | Justify if asked |
| EXPAND_STATUS_BAR | Swipe down opens notification shade (no notification access) | None, normal permission |
| QUERY_ADVANCED_PROTECTION_MODE | Hides the lock row when Android Advanced Protection is on | None, normal permission |
| Accessibility service (lock screen action only) | Double tap to lock, optional, user enables it | Accessibility services declaration, saved in Play Console (video https://youtu.be/aAAF63fYmsw) |

No device admin in the Play build, no INTERNET, no QUERY_ALL_PACKAGES.

## Accessibility service (Play build)

The Play build uses the accessibility service `LockService` (Android 9 and newer) for the double tap lock, so fingerprint unlock keeps working. The Play build has no device admin (no AdminReceiver, no device_admin.xml); on Android 8 and older, or with Advanced Protection on, double tap lock does nothing. The service reads no window content (`canRetrieveWindowContent=false`), listens to no events, is not an accessibility tool (`isAccessibilityTool=false`), and collects and shares no data. Data safety answers stay: no data collected, none shared. The earlier line "No AccessibilityService" is replaced by this section.

## State in Play Console (2026-12-17)

Data safety form: done, answers above (collects nothing, shares nothing). Automatic protection is turned off, because it needs minSdk 24 and the app keeps minSdk 21.
