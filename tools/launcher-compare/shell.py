"""Shared site shell (sticky nav, footer) for every page. `python3 -I shell.py` rewrites the shell in site/**/*.html."""
import pathlib, re

SITE = pathlib.Path(__file__).resolve().parents[2] / "site"
GH = "https://github.com/dracu-lah/sukkirilauncher"
_UNUSED = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3a9 9 0 1 0 0 18a9 9 0 0 0 0-18zM12 7v5l3 2" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>'


def top(up, active=""):
    def a(key, href, label):
        cur = ' aria-current="page"' if key == active else ""
        return f'<a href="{href}"{cur}>{label}</a>'
    nav = "".join([
        a("compare", f"{up}compare/index.html", "Compare"),
        a("guides", f"{up}guides/launcher-ram-usage.html", "Guides"),
        a("design", f"{up}design-system/index.html", "Design system"),
        f'<a href="{GH}" rel="noopener">GitHub</a>',
    ])
    return f"""<!--shell:top-->
<a class="skip" href="#main">Skip to content</a>
<header class="top"><div class="in">
<a class="brand" href="{up}index.html"><img src="{up}favicon.svg" width="32" height="32" alt=""><span>Sukkiri Launcher</span></a>
<nav class="mn" aria-label="Site">{nav}</nav>
<button class="tbtn" type="button" id="theme" aria-label="Colour theme: system" hidden>System</button>
</div></header>
<!--/shell:top-->"""


def foot(up):
    def col(title, links):
        return f'<div class="fc"><h2>{title}</h2><ul>' + "".join(f'<li><a href="{h}">{t}</a></li>' for t, h in links) + "</ul></div>"
    cols = "".join([
        col("Product", [("Features", f"{up}index.html#features"), ("Memory use", f"{up}index.html#compare"), ("Download", f"{up}index.html#download"), ("Design system", f"{up}design-system/index.html")]),
        col("Compare", [("All launchers", f"{up}compare/index.html"), ("vs Olauncher", f"{up}compare/sukkiri-vs-olauncher.html"), ("vs KISS", f"{up}compare/sukkiri-vs-kiss.html"), ("vs Kvaesitso", f"{up}compare/sukkiri-vs-kvaesitso.html")]),
        col("Guides", [("Launcher RAM usage", f"{up}guides/launcher-ram-usage.html")]),
        col("Project", [("GitHub", GH), ("Support", GH + "/issues")]),
        col("Legal", [("Privacy policy", f"{up}privacy.html"), ("Licence (GPLv3)", "https://www.gnu.org/licenses/gpl-3.0.html")]),
    ])
    return f"""<!--shell:foot-->
<footer class="bot"><div class="in">
<div class="fg"><div class="fb"><a class="brand" href="{up}index.html"><img src="{up}favicon.svg" width="32" height="32" alt=""><span>Sukkiri Launcher</span></a><p><a href="https://sukkirilauncher.com">sukkirilauncher.com</a></p></div>{cols}</div>
<p class="fine">Sukkiri Launcher, free software under GPLv3. Copyright 2026 Nevil Krishna K.{"<br>Google Play and the Google Play logo are trademarks of Google LLC." if PLAY_LIVE else ""}</p>
</div></footer>
<script src="{up}theme.js"></script>
<!--/shell:foot-->"""


PLAY_LIVE = False  # set True (and make the span an <a href="PLAY URL">) when the app is on Google Play


def badge(up):
    """Official Google Play badge, unmodified file. Hidden until PLAY_LIVE."""
    if not PLAY_LIVE:
        return ""
    return (f'<span class="gp"><span class="gpb" aria-disabled="true"><img src="{up}img/google-play-badge.png" width="646" height="250" alt="Get it on Google Play"></span>'
            '<span class="soon">Coming soon</span></span>')


def cta(up):
    return (f'<!--cta--><section class="cta"><h2>Get Sukkiri</h2><div class="row">{badge(up)}'
            f'<a class="btn" href="{GH}/releases" rel="noopener">Download APK on GitHub</a></div></section><!--/cta-->')


OG_IMG = "https://sukkirilauncher.com/img/og.png"
OG_ALT = "Sukkiri Launcher: tilted grid of real launcher screens in black and white"


def icons(up):
    return (f'<link rel="apple-touch-icon" href="{up}apple-touch-icon.png" sizes="180x180">\n'
            f'<link rel="manifest" href="{up}site.webmanifest">')


def head_meta(html, up):
    """Idempotent social and icon tags: large og.png card, apple-touch-icon, manifest."""
    html = re.sub(r'(<meta (?:property="og:image"|name="twitter:image") content=")[^"]*', r"\g<1>" + OG_IMG, html)
    html = re.sub(r'(<meta property="og:image:width" content=")\d+', r"\g<1>1200", html)
    html = re.sub(r'(<meta property="og:image:height" content=")\d+', r"\g<1>630", html)
    html = re.sub(r'(<meta property="og:image:alt" content=")[^"]*', r"\g<1>" + OG_ALT, html)
    html = html.replace('<meta name="twitter:card" content="summary">', '<meta name="twitter:card" content="summary_large_image">')
    if "apple-touch-icon" not in html.split("</head>")[0]:
        html = re.sub(r'(<link rel="icon"[^>]*>)', lambda m: m.group(1) + "\n" + icons(up), html, count=1)
    return html


def apply(html, up, active=""):
    """Replace the old or marked shell of one page."""
    html = head_meta(html, up)
    head_js = f'<script src="{up}theme.js"></script>'
    if "theme.js" not in html.split("</head>")[0]:
        html = html.replace("</head>", head_js + "\n</head>", 1)
    # drop old shell variants
    html = re.sub(r"<!--shell:top-->.*?<!--/shell:top-->\n?(<div class=\"wrap\">\n)?", "@@TOP@@", html, flags=re.S)
    html = re.sub(r"<!--shell:foot-->.*?<!--/shell:foot-->\n?", "@@FOOT@@", html, flags=re.S)
    html = re.sub(r'<div class="wrap[^"]*">\s*<header>.*?</header>\n?', "@@TOP@@", html, flags=re.S)
    html = re.sub(r"@@TOP@@(?=<main)", "@@TOP@@", html)
    html = re.sub(r'<a class="skip"[^>]*>[^<]*</a>\n?', "", html)
    html = re.sub(r"</main>\s*<footer>.*?</footer>\s*</div>\s*</body>", "</main>\n</div>\n@@FOOT@@\n</body>", html, flags=re.S)
    html = html.replace("@@TOP@@", top(up, active) + '\n<div class="wrap">\n')
    html = html.replace("@@FOOT@@", foot(up))
    html = re.sub(r"<!--badge-->.*?<!--/badge-->", lambda m: "<!--badge-->" + badge(up) + "<!--/badge-->", html, flags=re.S)
    if active == "compare":
        html = re.sub(r"<!--cta-->.*?<!--/cta-->", "", html, flags=re.S)
        html = html.replace("</main>", cta(up) + "\n</main>", 1)
    html = re.sub(r"<main(?![^>]*id=)", '<main id="main"', html, count=1)
    return html


if __name__ == "__main__":
    for f in sorted(SITE.rglob("*.html")):
        rel = f.relative_to(SITE)
        up = "../" * (len(rel.parts) - 1)
        if f.name == "404.html":
            up = "/"
        active = "compare" if rel.parts[0] == "compare" else "guides" if rel.parts[0] == "guides" else "design" if rel.parts[0] == "design-system" else ""
        t = f.read_text(encoding="utf-8")
        f.write_text(apply(t, up, active), encoding="utf-8")
        print("shell", rel)
