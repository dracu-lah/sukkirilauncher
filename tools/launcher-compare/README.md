# Launcher comparison

Measures Sukkiri against five free launchers from F-Droid and writes the numbers into the website.

| File | What |
| --- | --- |
| `launchers.tsv` | The five launchers: package, version, licence, local APK path, APK bytes, icon, source URL |
| `measure.sh` | Needs a phone on adb. Installs each APK, sets it as home app, reads TOTAL PSS x3 and cold start x5, restores the previous home app, uninstalls only what it installed. Writes `results.tsv` |
| `build_pages.py` | Scaffolds `site/compare/*.html` and `site/guides/launcher-ram-usage.html` (placeholders are a dash) |
| `render.py` | Reads `results.tsv`, writes `site/compare/data.json` and fills every `data-k` value in the static HTML |

## Method (why it is fair)

- Every PSS sample is the second `dumpsys meminfo` call. The first call on a fresh process reports a spike
  (Sukkiri 55 MB, settled 19 MB; same effect on the others) that the call provokes and that is gone on the next
  call, whatever the delay since launch. The old script sampled that first call after the first cold start, which
  gave Sukkiri 52 MB.
- Settled PSS: 10 s after HOME, 3 reads 5 s apart. Launch PSS: 3 s after each of the 5 cold starts (median).
- Cold start: 5 runs of Settings in front, `force-stop`, `am start -W` HOME intent; median of `TotalTime`.
- Keep the screen on and the phone idle (no builds or installs running) during a run.
- Publish the median of 3 full runs: `python3 -I tools/launcher-compare/combine.py run1.tsv run2.tsv run3.tsv`
  writes `results.tsv`.

## Run

```sh
SUKKIRI_APK=/path/to/sukkiri.apk tools/launcher-compare/measure.sh   # SUKKIRI_APK only if not installed
python3 -I tools/launcher-compare/render.py
```

The APKs in `launchers.tsv` live in a scratch folder. Download them again from
`https://f-droid.org/repo/<package>_<versionCode>.apk` if the path is gone. Treat them as untrusted
files; nothing in them is executed except by Android on the phone.

## Base URL

The site URL is `https://sukkirilauncher.com` in canonical links, Open Graph tags, JSON-LD,
`sitemap.xml`, `robots.txt` and `build_pages.py`. To change it:

```sh
grep -rl 'https://sukkirilauncher.com' site tools | xargs sed -i 's#https://sukkirilauncher.com#https://example.org#g'
```

Canonical and sitemap URLs have no `.html` (Cloudflare Pages redirects `.html` to the clean path).
Internal links keep `.html` so the pages also work when opened from disk.

## Notes

- Trackers: F-Droid lists no tracker anti-feature for these builds. Exodus Privacy was not queried.
- Lawnchair is not on F-Droid, so Unlauncher replaces it. Icon sources and licences are in `THIRD_PARTY_NOTICES.md`.
