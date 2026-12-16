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
| Device admin (force-lock only) | Double tap to lock, optional, user enables it | Disclose in listing; no form |

No AccessibilityService, no INTERNET, no QUERY_ALL_PACKAGES.
