# Play Console forms for 1.0.2

## Data safety
Answers are in store/data-safety.md and unchanged: collects nothing, shares nothing, no third-party SDKs, no INTERNET permission. The accessibility service reads no window content, so it does not change the answers. Gap filled: QUERY_ADVANCED_PROTECTION_MODE is now in the permission table.

## Accessibility services declaration (App content)
Text is in PLAY-STORE-READINESS.md (main repo root, gitignored), section "Play Console declaration text", and in store/data-safety.md for the service facts. Paste these four answers:
- Core functionality: "Sukkiri is a home screen launcher. The optional double tap to lock feature uses an AccessibilityService only to perform the system action GLOBAL_ACTION_LOCK_SCREEN, which locks the screen while keeping fingerprint unlock. This is the only use of the service."
- Accessibility tool: "No. The service is not designed to help people with disabilities. It is optional and the launcher works fully without it."
- Data: "The service does not read window content, does not observe accessibility events, and does not collect, store or share any user data. canRetrieveWindowContent is false."
- Disclosure: "Before Accessibility settings open, an in-app sheet explains that double tap locks the screen through an Android accessibility service, that Sukkiri does not read the screen, taps or typed text, and that nothing is collected or shared. The user can pick Continue, Not now or Don't ask again."
Video: recorded and uploaded as an unlisted YouTube link, https://youtu.be/aAAF63fYmsw. It shows double tap lock on the home screen, the disclosure sheet, then the system Accessibility toggle.
State: the declaration is saved in Play Console. Core purpose chosen: "App functionality". No sensitive data.
Note: the manifest still carries EXPAND_STATUS_BAR for the swipe-down notification shade. Declare it only if the form asks; it is a normal permission.

## Content rating
store/content-rating.md unchanged: IARC answers all No, expected Everyone / PEGI 3 / USK 0. Category: Utility.

## Target audience
13+ or 18+ only (not for children, avoids the Families policy). No appeal to children, no ads. Pick 18+ if unsure.

## Other App content items
Ads: No. App access: no login, all features reachable. News, government, health, financial: none. Privacy policy: https://sukkirilauncher.com/privacy (see blocker 4 in release-steps.md).
Usage access (PACKAGE_USAGE_STATS): declare as optional on-device screen time, nothing sent.

## State in Play Console (2026-12-17)

| Item | State |
|---|---|
| Privacy policy URL | Done, https://sukkirilauncher.com/privacy |
| Ads | Done, none |
| App access | Done, all features available without login |
| Target audience | Done, 18+ |
| Content rating | Done, Everyone / PEGI 3, contact nevilnicks4321@gmail.com |
| Data safety | Done, collects and shares nothing |
| Trader status | Not applicable |
| Accessibility services declaration | Saved, demo video https://youtu.be/aAAF63fYmsw (unlisted), use "App functionality", no sensitive data |
| Automatic protection | Turned off, it needs minSdk 24 and the app keeps minSdk 21 |
| Store listing | Name, short and full description match store/listing.md; tag "Launcher" |
| Closed testing, Alpha | 1.0.2 (code 102) in full rollout on 2026-12-17 to 178 countries |
| Internal testing | 1.0.2 is a draft |
| Tester list | "Sukkiri testers" |
