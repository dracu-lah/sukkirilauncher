# Contributing

- Open an issue before a large change. Keep the app small: framework APIs only, no new
  dependencies, no network permission, no analytics.
- Build with `app/build.sh` and test on a device or emulator before opening a pull request.
- New source files start with the header in [HEADER.txt](HEADER.txt). Contributions are
  accepted under GPL-3.0-or-later.
- Do not copy code, text, icons or artwork from other launchers.

## Releases (maintainers)

Pushing to `main` runs `.github/workflows/release.yml`. It publishes a release only when
`VERSION` names a tag (`v<VERSION_NAME>`) that does not exist yet, so bump `VERSION_NAME` and
`VERSION_CODE` in the same change. Releases are signed with a key kept in repository secrets
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD` and `KEY_ALIAS`; without them the release job fails and
nothing is published. The debug key is never used for releases.
