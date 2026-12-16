#!/usr/bin/env python3
"""Check site/: local links and images exist, JSON-LD parses, SEO tags present, img has alt/width/height."""
import json, pathlib, re, sys
from html.parser import HTMLParser
SITE = pathlib.Path(__file__).resolve().parents[2] / "site"
bad = []
class P(HTMLParser):
    def __init__(s): super().__init__(); s.refs=[]; s.ld=[]; s.meta=set(); s.inld=False; s.title=False; s.imgs=[]; s.canon=None
    def handle_starttag(s, t, a):
        a = dict(a)
        if t == "a" and a.get("href"): s.refs.append(a["href"])
        if t == "link" and a.get("href"):
            s.refs.append(a["href"])
            if a.get("rel") == "canonical": s.canon = a["href"]
        if t == "img": s.refs.append(a.get("src", "")); s.imgs.append(a)
        if t == "meta": s.meta.add(a.get("name") or a.get("property"))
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
        if re.match(r"(https?:|mailto:|#|data:)", r) or r == "":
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
    if f.name != "404.html":
        for m in ("description", "og:title", "og:description", "og:image", "og:url", "twitter:card", "viewport", "theme-color"):
            if m not in p.meta: bad.append(f"{rel}: missing meta {m}")
        if not p.canon: bad.append(f"{rel}: no canonical")
        if not p.ld: bad.append(f"{rel}: no JSON-LD")
print("\n".join(bad) or "site OK"); sys.exit(1 if bad else 0)
