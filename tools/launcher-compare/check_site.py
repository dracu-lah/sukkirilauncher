#!/usr/bin/env python3
"""Check site/: local links and images exist, JSON-LD parses, SEO tags present, img has alt/width/height."""
import json, pathlib, re, sys
from html.parser import HTMLParser
SITE = pathlib.Path(__file__).resolve().parents[2] / "site"
bad = []
class P(HTMLParser):
    def __init__(s): super().__init__(); s.refs=[]; s.ld=[]; s.meta=set(); s.inld=False; s.title=False; s.imgs=[]; s.canon=None; s.mc={}; s.rels=set()
    def handle_starttag(s, t, a):
        a = dict(a)
        if t == "a" and a.get("href"): s.refs.append(a["href"])
        if t == "link" and a.get("href"):
            s.refs.append(a["href"])
            if a.get("rel") == "canonical": s.canon = a["href"]
        if t == "img": s.refs.append(a.get("src", "")); s.imgs.append(a)
        if t == "meta": s.meta.add(a.get("name") or a.get("property")); s.mc[a.get("name") or a.get("property")] = a.get("content", "")
        if t == "link": s.rels.add(a.get("rel"))
        if t == "script" and a.get("type") == "application/ld+json": s.inld = True; s.ld.append("")
        if t == "title": s.title = True
    def handle_endtag(s, t):
        if t == "script": s.inld = False
        if t == "title": s.title = False
    def handle_data(s, d):
        if s.inld: s.ld[-1] += d
for f in sorted(SITE.rglob("*.html")):
    p = P(); p.feed(f.read_text(encoding="utf-8"))
    rel = f.relative_to(SITE)
    for r in p.refs:
        if re.match(r"(https?:|mailto:|#|data:)", r) or r in ("", "/download"):  # /download is a Worker route
            continue
        path = r.split("#")[0].split("?")[0]
        tgt = (SITE / path.lstrip("/")) if path.startswith("/") else (f.parent / path)
        if tgt.is_dir(): tgt = tgt / "index.html"
        if not tgt.exists() and tgt.with_name(tgt.name + ".html").exists(): tgt = tgt.with_name(tgt.name + ".html")
        if not tgt.exists(): bad.append(f"{rel}: broken {r}")
    for i in p.imgs:
        for k in ("alt", "width", "height"):
            if k not in i: bad.append(f"{rel}: img {i.get('src')} missing {k}")
    for j in p.ld:
        try: json.loads(j)
        except Exception as e: bad.append(f"{rel}: JSON-LD invalid {e}")
    for r in ("apple-touch-icon", "manifest"):
        if r not in p.rels: bad.append(f"{rel}: missing link rel={r}")
    if f.name != "404.html":
        for m in ("description", "og:title", "og:description", "og:image", "og:url", "twitter:card", "viewport", "theme-color"):
            if m not in p.meta: bad.append(f"{rel}: missing meta {m}")
        if not p.canon: bad.append(f"{rel}: no canonical")
        elif not p.canon.startswith("https://sukkirilauncher.com/"): bad.append(f"{rel}: canonical not absolute {p.canon}")
        if p.mc.get("og:url") != p.canon: bad.append(f"{rel}: og:url differs from canonical")
        for m in ("og:image", "twitter:image"):
            if p.mc.get(m) != "https://sukkirilauncher.com/img/og.png": bad.append(f"{rel}: {m} is not the og.png card")
        if p.mc.get("twitter:card") != "summary_large_image": bad.append(f"{rel}: twitter:card is not summary_large_image")
        for m in ("og:image:width", "og:image:height", "og:image:alt", "og:type", "og:site_name", "twitter:title", "twitter:description"):
            if not p.mc.get(m): bad.append(f"{rel}: missing meta {m}")
        if not p.ld: bad.append(f"{rel}: no JSON-LD")
try:
    from PIL import Image
    if Image.open(SITE / "img/og.png").size != (1200, 630): bad.append("img/og.png is not 1200x630")
    if Image.open(SITE / "apple-touch-icon.png").size != (180, 180): bad.append("apple-touch-icon.png is not 180x180")
except ImportError: pass
try: json.loads((SITE / "site.webmanifest").read_text())["icons"]
except Exception as e: bad.append(f"site.webmanifest invalid {e}")
_i = (SITE / "index.html").read_text(encoding="utf-8")
_ld = [json.loads(m) for m in re.findall(r'<script type="application/ld\+json">(.*?)</script>', _i, re.S)]
_app = next((d for d in _ld if d.get("@type") == "SoftwareApplication"), None)
if not _app: bad.append("index.html: no SoftwareApplication JSON-LD")
else:
    for k in ("fileSize", "downloadUrl", "operatingSystem", "applicationCategory", "offers"):
        if k not in _app: bad.append(f"index.html: SoftwareApplication missing {k}")
if not any(d.get("@type") == "FAQPage" for d in _ld): bad.append("index.html: no FAQPage JSON-LD")
if "<h1>" not in _i or _i.count("<h1") != 1: bad.append("index.html: need exactly one h1")
print("\n".join(bad) or "site OK"); sys.exit(1 if bad else 0)
