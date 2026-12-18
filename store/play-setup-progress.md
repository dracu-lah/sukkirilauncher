# Play Console setup progress (handoff)

Console app: Sukkiri Launcher, package `com.sukkirilauncher` (app.sukkiri was taken).
App URL base: https://play.google.com/console/u/0/developers/5999119471548607398/app/4973101327673362483/
Driven in Zen via swaymsg (cursor set/press) + wtype + grim; helper was in the session scratchpad (ui.sh: click X Y, type, combo ctrl l, go <path>, shot).
Mouse wheel and PageDown barely scroll the Console; navigate by URL instead. Invalid paths fall back to Home (careful: Home shows a delete button per app).

| Step | Status |
|---|---|
| Create app (App, Free, declarations ticked, automatic protection ON) | Done |
| Privacy policy https://sukkirilauncher.com/privacy | Done |
| App access, Ads, Content rating, Target audience, Data safety, other declarations | Todo (answers in content-rating.md, data-safety.md) |
| Main store listing + graphics (web/public/icon-512.png, graphics/out/*) | Todo (text in listing.md) |
| Closed testing track, testers list, countries, AAB, notes (release-notes.md) | Todo; stop before "Send for review" (user does it) |
| AAB as com.sukkirilauncher | Built via aapt2 --rename-manifest-package, but debug-signed: needs upload keystore + SUKKIRI_KEYSTORE / SUKKIRI_KS_PASS / SUKKIRI_KS_ALIAS, then app/build-aab.sh |
