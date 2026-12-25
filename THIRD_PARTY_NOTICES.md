# Third-party notices

Sukkiri is distributed under the GNU General Public License, version 3 or (at your option) any
later version (GPL-3.0-or-later). It contains the components below. Their copyrights remain with
their authors, and their licence terms continue to apply.

## Hugeicons Free (Stroke Rounded)

Source: `@hugeicons/core-free-icons` 4.4.0 (<https://hugeicons.com>,
<https://www.npmjs.com/package/@hugeicons/core-free-icons>). Only the icons the app uses are
included, converted to Android vector drawables. Licence text copied from the package's
`LICENSE.md` (checked against 4.4.0; recheck on upgrade):

    MIT License

    Copyright (c) 2025 Hugeicons

    Permission is hereby granted, free of charge, to any person obtaining a copy
    of this software and associated documentation files (the "Software"), to deal
    in the Software without restriction, including without limitation the rights
    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
    copies of the Software, and to permit persons to whom the Software is
    furnished to do so, subject to the following conditions:

    The above copyright notice and this permission notice shall be included in all
    copies or substantial portions of the Software.

    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
    SOFTWARE.

## Octicons: mark-github

`app/res/drawable/ic_github.xml` uses the `mark-github` path of GitHub Octicons
(<https://github.com/primer/octicons>), MIT License, Copyright (c) GitHub, Inc. GitHub and the
GitHub mark are trademarks of GitHub, Inc.; the mark only names the link to the source code.
The coffee cup, heart and bug icons are drawn for Sukkiri. The cup is a plain cup, not the Buy Me
a Coffee logo (their kit allows the mark only on yellow, unmodified).

## Launcher icons on the comparison pages

`site/img/launchers/` holds the launcher icons shown on the website's comparison pages (`site/compare/`).
They are not part of the app. Each file is the original PNG, unmodified, fetched from the project's
own source repository at the commit shown. The icons belong to their authors and are shown only to
identify the app being compared (nominative use). Sukkiri is not affiliated with these projects.

| File | Launcher | Licence of the project (F-Droid metadata) | Source |
| --- | --- | --- | --- |
| `olauncher.png` | Olauncher | GPL-3.0-only | https://github.com/tanujnotes/Olauncher/blob/480d8973193f3e6d46144fcd57a809b69775aa83/app/src/main/ic_launcher-playstore.png |
| `kiss.png` | KISS launcher | GPL-3.0-only | https://github.com/Neamar/KISS/blob/ad1b8bdace4ef6c5170e2150a7d8f108ab3d5aaf/fastlane/metadata/android/en-US/images/icon.png |
| `ulauncher.png` | µLauncher | MIT | https://github.com/jrpie/Launcher/blob/c244d45bf9cd745dbff7d2a3949756bcc5f7eb66/app/src/main/ic_launcher-playstore.png |
| `kvaesitso.png` | Kvaesitso | GPL-3.0-or-later | https://github.com/MM2-0/Kvaesitso/blob/ea31286a040d0f3dbcce6811e01c2867cd0eaeff/assets/icons/ic_launcher.png |
| `unlauncher.png` | Unlauncher | MIT | https://github.com/jkuester/unlauncher/blob/c0885bee38e79a5ede964a9e53dff2ab2a0e99ec/app/src/main/ic_launcher-playstore.png |

Lawnchair was considered and left out: it is not on F-Droid.

## Google Play badge

`site/img/google-play-badge.png` is the official English "Get it on Google Play" badge, the original file from https://play.google.com/intl/en_us/badges/ (`en_badge_web_generic.png`), unmodified. It is used under the Google Play badge guidelines: no recolouring, no opacity change, no cropping, its clear space kept and shown at least 40 px high. It is shown without a link until the app is live on Google Play. Google Play and the Google Play logo are trademarks of Google LLC.

## Adwaita Sans

`store/graphics/fonts/AdwaitaSans-Regular.ttf` is Adwaita Sans by the GNOME Project, based on Inter by Rasmus Andersson, licensed under the SIL Open Font License 1.1. It is used only to render the store and social graphics; the app does not ship it.

## Material Symbols: call

The handset in the Home phone button (`PHONE` in `app/src/app/sukkiri/Ic.java`) uses the rounded
`call` path of Google's Material icons (<https://github.com/google/material-design-icons>),
Apache License, Version 2.0 (<https://www.apache.org/licenses/LICENSE-2.0>).
