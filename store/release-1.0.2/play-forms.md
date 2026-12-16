# Play Console forms for 1.0.2

## Data safety
Answers are in store/data-safety.md and unchanged: collects nothing, shares nothing, no third-party SDKs, no INTERNET permission. The accessibility service reads no window content, so it does not change the answers. Gap filled: QUERY_ADVANCED_PROTECTION_MODE is now in the permission table.

## Accessibility declaration (App content, Permissions Declaration Form)
Text is in PLAY-STORE-READINESS.md (main repo root, gitignored), section "Play Console declaration text", and in store/data-safety.md for the service facts. Paste these four answers:
- Core functionality: "Sukkiri is a home screen launcher. The optional double tap to lock feature uses an AccessibilityService only to perform the system action GLOBAL_ACTION_LOCK_SCREEN, which locks the screen while keeping fingerprint unlock. This is the only use of the service."
- Accessibility tool: "No. The service is not designed to help people with disabilities. It is optional and the launcher works fully without it."
- Data: "The service does not read window content, does not observe accessibility events, and does not collect, store or share any user data. canRetrieveWindowContent is false."
- Disclosure: "Before Accessibility settings open, an in-app sheet explains that double tap locks the screen through an Android accessibility service, that Sukkiri does not read the screen, taps or typed text, and that nothing is collected or shared. The user can pick Continue, Not now or Don't ask again."
Video (still needed, you record it): double tap lock on the home screen, the disclosure sheet (Setup > Accessibility service), then the system Accessibility toggle. 30 to 60 seconds, upload as an unlisted YouTube link or a file.
Note: the manifest still carries EXPAND_STATUS_BAR for the swipe-down notification shade. Declare it only if the form asks; it is a normal permission.

## Content rating
store/content-rating.md unchanged: IARC answers all No, expected Everyone / PEGI 3 / USK 0. Category: Utility.

## Target audience
13+ or 18+ only (not for children, avoids the Families policy). No appeal to children, no ads. Pick 18+ if unsure.

## Other App content items
Ads: No. App access: no login, all features reachable. News, government, health, financial: none. Privacy policy: https://sukkirilauncher.com/privacy (see blocker 4 in release-steps.md).
Usage access (PACKAGE_USAGE_STATS): declare as optional on-device screen time, nothing sent.
