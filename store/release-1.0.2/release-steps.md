# Release 1.0.2: steps for the user

Run from the repo root on `main`, after the size loop ends and this branch is merged. The date in CHANGELOG.md says 2026-12-16: change it if you ship later.

## Blockers to clear first
1. The privacy policy is wrong for the Play build. site/privacy.html line 55 says the Play build uses device admin; 1.0.2 Play uses the accessibility service only. Edit lines 54 and 55 (accessibility: GitHub and Play builds, Android 9 and newer; device admin: GitHub build on Android 8 and older only), then deploy the site yourself. Play reviewers compare the policy with the declaration.
2. The site FAQ in site/index.html ("Does double tap to lock keep fingerprint unlock?") has the same stale device admin text. Same fix. Sizes ("90 KB", schema fileSize) are also stale; change to about 75 KB if you want them to match.
3. The accessibility declaration video must be recorded (see play-forms.md). Without it the declaration is rejected.
4. Personal developer account: production needs a closed test with 12 testers for 14 days first (PLAY-STORE-READINESS.md). Skip if already done.
5. Checked, no blocker: targetSdk 36 (build-aab.sh), minSdk 21, no native code so 16 KB page size is fine, no INTERNET, no QUERY_ALL_PACKAGES, AAB package com.sukkirilauncher. Play App Signing needs your upload key: GitHub secrets KEYSTORE_BASE64, KEYSTORE_PASSWORD and KEY_ALIAS must be set. Re-check Play's target API deadline on the day.

## Steps
1. Bump the version.
```
printf 'VERSION_NAME=1.0.2\nVERSION_CODE=102\n' > VERSION
```
Check: `cat VERSION`; CHANGELOG.md has a `## 1.0.2` section (release.yml fails without it).

2. Commit and push to main. release.yml runs on every push to main, finds no tag v1.0.2, builds the APK and the AAB, signs both with the release key, then creates the tag and the GitHub release by itself. Do not tag by hand: an existing tag makes the workflow skip.
```
git add VERSION CHANGELOG.md && git commit -m "Release 1.0.2" && git push origin main
```
Check: `gh run watch` shows workflow "Release" green, including the zopfli and signing steps.

3. Download the AAB and verify it.
```
mkdir -p /tmp/sukkiri-1.0.2 && gh release download v1.0.2 -D /tmp/sukkiri-1.0.2
cd /tmp/sukkiri-1.0.2 && sha256sum -c Sukkiri-v1.0.2.sha256
```
Check: the release has Sukkiri-v1.0.2.apk, .aab, .sha256 and the notes from CHANGELOG.md; sha256sum prints OK twice.

4. Play Console, internal testing: Testing > Internal testing > Create new release > upload Sukkiri-v1.0.2.aab. Release notes: paste store/release-1.0.2/whats-new.txt (352 characters, limit 500). Save, review, roll out to internal testers.
Check: Console shows version 102 (1.0.2) with no errors; install from the opt-in link on a phone, set it as home, turn on the accessibility service, double tap to lock.

5. App content (once, before production): Accessibility declaration plus video, Data safety, Content rating, Target audience, Ads, Usage access. Text is in store/release-1.0.2/play-forms.md, store/data-safety.md and store/content-rating.md. Listing text is in store/listing.md (short description 57 characters).
Check: the App content page shows every item complete, no warnings.

6. Production: Production > Create new release > "Add from library", pick the same 102 bundle (no new upload) > same release notes > Send for review.
Check: status "In review". The accessibility declaration is the item most likely to be questioned; answer with the play-forms.md text.

## Screenshots
Existing files in store/graphics/out (screenshot-1 to 6, feature-graphic.png, og.png) are still accurate: the look did not change. The home hint only shows while Sukkiri is not the default home app, so screenshot-3-home.png stays right. None of them mentions a size or device admin. Optional new shot: the app list with the scroll to top button (needs a phone; not required). Play needs at least 2 phone screenshots (you have 6), the 512 icon (site/icon-512.png) and the 1024x500 feature graphic (feature-graphic.png).

## After release
- Update the site FAQ "Where do I get it?" and the README when Play goes live.
- `gh release view v1.0.2` for the GitHub side. Play review can take days.
