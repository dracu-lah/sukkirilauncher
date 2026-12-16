#!/usr/bin/env python3
"""Scaffold the comparison pages and the guide (static HTML with '—' placeholders).

Run once, or again after editing the text here. Then run render.py to fill in numbers.
Stdlib only. Usage: python3 -I tools/launcher-compare/build_pages.py
"""
import csv
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import shell  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[2]
SITE = ROOT / "site"
BASE = "https://sukkirilauncher.com"  # change with the sed in README.md
DATE = "2026-12-16"
OG = BASE + "/img/og.png"


def read_launchers():
    with open(pathlib.Path(__file__).with_name("launchers.tsv"), encoding="utf-8") as f:
        return list(csv.DictReader(f, delimiter="\t"))


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")


def head(title, desc, canon, ld, up):
    """Shared <head>. canon is the clean URL path ('/compare/'), up is '' or '../'."""
    url = BASE + canon
    ld_tags = "\n".join('<script type="application/ld+json">%s</script>' % json.dumps(x, ensure_ascii=False, separators=(",", ":")) for x in ld)
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>{esc(title)}</title>
<meta name="description" content="{esc(desc)}">
<meta name="robots" content="index,follow,max-image-preview:large">
<meta name="color-scheme" content="dark light">
<meta name="theme-color" content="#000000" media="(prefers-color-scheme: dark)">
<meta name="theme-color" content="#FFFFFF" media="(prefers-color-scheme: light)">
<link rel="canonical" href="{url}">
<link rel="icon" href="{up}favicon.svg" type="image/svg+xml">
{shell.icons(up)}
<meta property="og:type" content="website">
<meta property="og:site_name" content="Sukkiri Launcher">
<meta property="og:title" content="{esc(title)}">
<meta property="og:description" content="{esc(desc)}">
<meta property="og:url" content="{url}">
<meta property="og:image" content="{OG}">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:image:alt" content="{shell.OG_ALT}">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="{esc(title)}">
<meta name="twitter:description" content="{esc(desc)}">
<meta name="twitter:image" content="{OG}">
<link rel="stylesheet" href="{up}sukkiri.css">
{ld_tags}
</head>
"""


def top(title, up, back, active="", cls=""):
    return "<body>\n" + shell.top(up, active) + '\n<div class="wrap">\n<main id="main"' + (f' class="{cls}"' if cls else "") + '>\n'


def foot(up, cta=False):
    return (shell.cta(up) + "\n" if cta else "") + "</main>\n</div>\n" + shell.foot(up) + "\n</body>\n</html>\n"



def crumb_ld(items):
    return {"@context": "https://schema.org", "@type": "BreadcrumbList",
            "itemListElement": [{"@type": "ListItem", "position": i + 1, "name": n, "item": BASE + p} for i, (n, p) in enumerate(items)]}


def k(key, text="—"):
    return f'<span data-k="{key}">{text}</span>'


METHOD = """<section id="method"><h2>How we measured</h2>
<div class="card prose"><p>Device: <span data-k="meta.device">—</span>, Android <span data-k="meta.android">—</span>. Measured on <span data-k="meta.date">—</span>.</p>
<p>Each launcher was installed from its F-Droid APK, set as the home app, and the Home key was pressed. After 10 seconds we read TOTAL PSS from <code>dumpsys meminfo</code> three times, 5 seconds apart. Each read is the second call: the first call on a fresh process reports a short-lived spike that the call itself causes. PSS is the app's share of memory, with shared pages split between the processes that use them.</p>
<p>Then each launcher is cold started 5 times: another app in front, <code>am force-stop</code>, then the Home intent through <code>am start -W</code>. Cold start is the median of the 5 times <code>am</code> reports. Launch RAM is the median of 5 PSS reads, 3 seconds after each cold start. The whole run was repeated 3 times and the table shows the median of the 3 runs. Installed size is the size of the app's code folder. All launchers ran with default settings and no widgets or icon packs. One device: treat small differences as noise. The script is <code>tools/launcher-compare/measure.sh</code> and you can run it yourself; see the <a href="../guides/launcher-ram-usage.html">guide</a>.</p></div></section>
"""

ROWS = [
    ("RAM, TOTAL PSS", "pss_mb"),
    ("APK size", "apk_kb"),
    ("Installed size", "installed_mb"),
    ("Cold start", "cold_ms"),
    ("Licence", "licence"),
    ("Internet permission", "internet"),
    ("Trackers (F-Droid)", "trackers"),
    ("Version tested", "version"),
]


def apk_sizes():
    out = {}
    with open(pathlib.Path(__file__).with_name("results.tsv"), encoding="utf-8") as f:
        for r in csv.DictReader(f, delimiter="\t"):
            out[r["slug"]] = int(r["apk_bytes"])
    return out


def size_text(b):
    return f"{b / 1e6:.1f} MB" if b >= 1e6 else f"{round(b / 1000)} KB"


def compare_page(L, o):
    slug, name = L["slug"], L["name"]
    title = f"Sukkiri vs {name}: 90 KB APK, RAM and permissions"
    sz = apk_sizes().get(slug)
    other = f" {name} is {size_text(sz)}." if sz else ""
    desc = f"Sukkiri is a minimal low RAM launcher under 100 KB (90 KB APK).{other} Measured next to {name} on one phone: RAM, cold start, permissions."
    canon = f"/compare/sukkiri-vs-{slug}"
    ld = [
        {"@context": "https://schema.org", "@type": "Article", "headline": title, "description": desc,
         "datePublished": DATE, "dateModified": DATE, "inLanguage": "en", "mainEntityOfPage": BASE + canon,
         "author": {"@type": "Person", "name": "Nevil Krishna K"},
         "publisher": {"@type": "Organization", "name": "Sukkiri Launcher", "logo": {"@type": "ImageObject", "url": BASE + "/favicon.svg"}},
         "image": OG},
        crumb_ld([("Sukkiri", "/"), ("Compare", "/compare/"), (f"Sukkiri vs {name}", canon)]),
    ]
    h = head(title, desc, canon, ld, "../")
    b = top("Compare", "../", "index.html", "compare")
    b += f"""<p class="crumbs"><a href="../index.html">Sukkiri</a> / <a href="index.html">Compare</a> / {esc(name)}</p>
<h1>Sukkiri vs {esc(name)}</h1>
<p class="lead">Two Android launchers, same phone, same method. {esc(name)} is free software ({esc(o['licence'])}). Sukkiri is not affiliated with it.</p>
<p class="sub" data-k="{slug}.summary">Measurements have not been added yet.</p>
<section class="vs" aria-label="The two launchers">
<div class="card"><img class="aic" src="../favicon.svg" width="72" height="72" alt="Sukkiri icon"><b>Sukkiri</b><span>Minimal launcher</span></div>
<div class="card"><img class="aic" src="../img/launchers/{o['icon_file'].split('/')[-1]}" width="72" height="72" alt="{esc(name)} icon"><b>{esc(name)}</b><span class="mono">{esc(o['package'])}</span></div>
</section>
<section id="table"><h2>The numbers</h2>
<div class="tw"><table>
<thead><tr><th scope="col">Measure</th><th scope="col">Sukkiri</th><th scope="col">{esc(name)}</th></tr></thead>
<tbody>
"""
    for label, key in ROWS:
        b += f'<tr><th scope="row">{label}</th><td class="num">{k("sukkiri." + key)}</td><td class="num">{k(slug + "." + key)}</td></tr>\n'
    b += """</tbody></table></div>
<p class="src">Lower is smaller for RAM, size and start time. A dash means that number has not been measured yet.</p></section>
"""
    b += METHOD
    others = [x for x in read_launchers() if x["slug"] != slug]
    links = " &middot; ".join(f'<a href="sukkiri-vs-{x["slug"]}.html">{esc(x["name"])}</a>' for x in others)
    b += f"""<section><h2>More comparisons</h2><p class="sub"><a href="index.html">All launchers</a> &middot; {links}</p></section>
"""
    return h + b + foot("../", True)


def index_page(rows):
    title = "Launcher APK size and RAM: Sukkiri (90 KB) vs five"
    desc = "Lightweight launcher APK size and RAM compared: Sukkiri (90 KB, under 100 KB) next to Olauncher, KISS, µLauncher, Kvaesitso and Unlauncher."
    canon = "/compare/"
    ld = [
        {"@context": "https://schema.org", "@type": "ItemList", "name": "Android launchers compared with Sukkiri",
         "itemListElement": [{"@type": "ListItem", "position": i + 1, "name": f"Sukkiri vs {r['name']}", "url": f"{BASE}/compare/sukkiri-vs-{r['slug']}"} for i, r in enumerate(rows)]},
        crumb_ld([("Sukkiri", "/"), ("Compare", "/compare/")]),
    ]
    h = head(title, desc, canon, ld, "../")
    b = top("Compare", "../", "../index.html", "compare")
    b += """<p class="crumbs"><a href="../index.html">Sukkiri</a> / Compare</p>
<h1>Sukkiri next to other launchers</h1>
<p class="lead">Looking for a low RAM launcher? Numbers for Sukkiri Launcher and five open-source launchers, measured the same way.</p>
<section id="overview"><h2>Overview</h2>
<div class="tw"><table>
<thead><tr><th scope="col">Launcher</th><th scope="col">RAM (PSS)</th><th scope="col">APK</th><th scope="col">Installed</th><th scope="col">Licence</th><th scope="col">Internet</th><th scope="col">Trackers</th></tr></thead>
<tbody>
"""
    def tr(slug, name, icon, alt, link):
        nm = f'<a href="{link}">{esc(name)}</a>' if link else f"<b>{esc(name)}</b>"
        return (f'<tr><th scope="row"><span class="cell"><img class="aic sm" src="{icon}" width="36" height="36" alt="{esc(alt)}" loading="lazy">{nm}</span></th>'
                + "".join(f'<td class="num">{k(slug + "." + key)}</td>' for key in ("pss_mb", "apk_kb", "installed_mb", "licence", "internet", "trackers")) + "</tr>\n")
    b += tr("sukkiri", "Sukkiri", "../favicon.svg", "Sukkiri icon", None)
    for r in rows:
        b += tr(r["slug"], r["name"], "../img/launchers/" + r["icon_file"].split("/")[-1], r["name"] + " icon", f"sukkiri-vs-{r['slug']}.html")
    b += """</tbody></table></div>
<p class="src">RAM is the median of three TOTAL PSS readings per run, over three runs. Trackers are those listed by F-Droid for the build tested. A dash means that number has not been measured yet. Sukkiri is not affiliated with the other projects.</p></section>
<section id="pages"><h2>Side by side</h2><div class="stack">
"""
    for r in rows:
        b += f'<a class="item link" href="sukkiri-vs-{r["slug"]}.html"><span class="tx"><span class="ti">Sukkiri vs {esc(r["name"])}</span><span class="su">{esc(r["licence"])}, version {esc(r["version"])}</span></span></a>\n'
    b += "</div></section>\n"
    b += METHOD
    b += """<section><h2>Measure it yourself</h2><p class="sub">The script and the exact commands are in the <a href="../guides/launcher-ram-usage.html">guide to measuring launcher RAM</a>.</p></section>
"""
    return h + b + foot("../", True)


def guide_page(rows):
    title = "How much RAM does an Android launcher use, and how to measure it yourself"
    desc = "Measure a low RAM launcher with adb: what PSS means, which commands read memory and cold start. Sukkiri, a 90 KB launcher, is the example."
    canon = "/guides/launcher-ram-usage"
    ld = [
        {"@context": "https://schema.org", "@type": "Article", "headline": title, "description": desc,
         "datePublished": DATE, "dateModified": DATE, "inLanguage": "en", "mainEntityOfPage": BASE + canon,
         "author": {"@type": "Person", "name": "Nevil Krishna K"},
         "publisher": {"@type": "Organization", "name": "Sukkiri Launcher", "logo": {"@type": "ImageObject", "url": BASE + "/favicon.svg"}},
         "image": OG},
        crumb_ld([("Sukkiri", "/"), ("Guides", "/guides/launcher-ram-usage"), ("Launcher RAM usage", canon)]),
        {"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": [
            {"@type": "Question", "name": "Which number should I read from dumpsys meminfo?",
             "acceptedAnswer": {"@type": "Answer", "text": "Read TOTAL PSS. It counts the memory the launcher uses plus its share of pages it shares with other processes. Read it after the launcher has sat on the home screen for about 10 seconds, three times, and keep the median."}},
            {"@type": "Question", "name": "Why do my numbers differ from a published table?",
             "acceptedAnswer": {"@type": "Answer", "text": "Memory use depends on the phone, the Android version, the number of installed apps, widgets, wallpaper and icon packs. Compare launchers only on the same phone in the same session."}},
            {"@type": "Question", "name": "Does a lower RAM number mean a faster launcher?",
             "acceptedAnswer": {"@type": "Answer", "text": "Not by itself. RAM, cold start time and battery use are separate measures, and a launcher with more features can still feel fast."}}]},
    ]
    h = head(title, desc, canon, ld, "../")
    b = top("Guides", "../", "../index.html", "guides", "narrow")
    links = "".join(f'<li><a href="../compare/sukkiri-vs-{r["slug"]}.html">Sukkiri vs {esc(r["name"])}</a></li>' for r in rows)
    b += f"""<p class="crumbs"><a href="../index.html">Sukkiri</a> / Guides / Launcher RAM usage</p>
<h1>How much RAM does an Android launcher use, and how to measure it yourself</h1>
<p class="lead">A launcher always runs, so size and memory matter. Sukkiri is a 90 KB APK and sits at about 18.6 MB RAM in our test. Read your own launcher's memory with adb: right number, repeated. See the <a href="../compare/index.html">size and RAM comparison</a>.</p>
<div class="prose">
<section id="what"><h2>What to measure</h2>
<p>Android reports several memory numbers. <strong>PSS</strong> (proportional set size) counts the app's own pages plus an equal share of pages it shares with other processes. It is the number to compare between apps. <strong>RSS</strong> counts shared pages in full, so it reads higher and double counts shared libraries.</p>
<p>A fresh launcher grows for a few seconds while it loads the app list and icons. Wait before you read.</p></section>
<section id="steps"><h2>Steps</h2>
<p>You need a phone with USB debugging on and <code>adb</code> on your computer. Use the same phone for every launcher, with the screen on and no widgets.</p>
<p>1. Install the launcher and make it the home app. The command names the package of the launcher; <code>0</code> is the user id.</p>
<pre>adb install launcher.apk
adb shell cmd role get-role-holders android.app.role.HOME
adb shell cmd role add-role-holder android.app.role.HOME com.example.launcher 0
adb shell input keyevent KEYCODE_HOME</pre>
<p>The second line prints the current home app. Write it down so you can set it back.</p>
<p>2. Wait 10 seconds, then read memory. Run the command once and ignore it: the first read on a fresh process shows a short spike that the call itself causes. Then read three times, 5 seconds apart, and keep the middle value.</p>
<pre>adb shell dumpsys meminfo com.example.launcher | grep -i "TOTAL"</pre>
<p>The figure after <code>TOTAL PSS:</code> is in kilobytes. Divide by 1024 for megabytes.</p>
<p>3. Measure a cold start: stop the app, then start the home intent and read the time.</p>
<pre>adb shell am force-stop com.example.launcher
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME</pre>
<p><code>TotalTime</code> is in milliseconds. Android may restart a stopped home app on its own, so wait a few seconds after the stop.</p>
<p>4. Read the size on disk and the permissions.</p>
<pre>adb shell pm path com.example.launcher
adb shell dumpsys package com.example.launcher | grep -i "permission"
aapt2 dump permissions launcher.apk</pre>
<p>5. Put things back: set the old home app again and uninstall what you added.</p>
<pre>adb shell cmd role add-role-holder android.app.role.HOME com.previous.launcher 0
adb uninstall com.example.launcher</pre></section>
<section id="script"><h2>The script we use</h2>
<p><code>tools/launcher-compare/measure.sh</code> in the repository does all of this for each launcher in <code>launchers.tsv</code>, restores your home app and removes only what it installed.</p></section>
<section id="caveats"><h2>Things that change the result</h2>
<ul><li>Phone model, Android version and total RAM.</li><li>How many apps are installed. Most launchers build a list of them.</li><li>Widgets, live wallpapers, icon packs and suggestions.</li><li>A single run. Repeat on another day before you trust a small gap.</li></ul></section>
<section id="faq"><h2>Questions</h2>
<h3>Which number should I read from dumpsys meminfo?</h3><p>Read TOTAL PSS. Read it after the launcher has sat on the home screen for about 10 seconds, three times, and keep the median.</p>
<h3>Why do my numbers differ from a published table?</h3><p>Memory use depends on the phone, the Android version, the number of installed apps, widgets, wallpaper and icon packs. Compare launchers only on the same phone in the same session.</p>
<h3>Does a lower RAM number mean a faster launcher?</h3><p>Not by itself. RAM, cold start time and battery use are separate measures, and a launcher with more features can still feel fast.</p></section>
<section id="results"><h2>Our results</h2>
<p>Sukkiri compared with five F-Droid launchers, measured this way:</p>
<ul>{links}</ul>
<p><a href="../compare/index.html">See the overview table</a>.</p></section>
</div>
"""
    return h + b + foot("../")


def main():
    rows = read_launchers()
    (SITE / "compare").mkdir(exist_ok=True)
    (SITE / "guides").mkdir(exist_ok=True)
    (SITE / "compare" / "index.html").write_text(index_page(rows), encoding="utf-8")
    for r in rows:
        (SITE / "compare" / f"sukkiri-vs-{r['slug']}.html").write_text(compare_page(r, r), encoding="utf-8")
    (SITE / "guides" / "launcher-ram-usage.html").write_text(guide_page(rows), encoding="utf-8")
    print("wrote", len(rows) + 2, "pages")


if __name__ == "__main__":
    main()
