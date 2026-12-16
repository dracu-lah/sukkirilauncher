#!/usr/bin/env python3
"""Read results.tsv (+ launchers.tsv), write site/compare/data.json and fill every
<... data-k="slug.field">value</...> in site/compare/*.html and site/guides/*.html.
Missing numbers stay as a dash. Stdlib only. Usage: python3 -I tools/launcher-compare/render.py [results.tsv]
"""
import csv
import json
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
SITE = HERE.parents[1] / "site"
DASH = "—"
STATIC_SUKKIRI = {"licence": "GPL-3.0-or-later", "internet": "No", "trackers": "0", "version": DASH}


def tsv(p):
    if not p.exists():
        return []
    with open(p, encoding="utf-8") as f:
        return list(csv.DictReader(f, delimiter="\t"))


def num(s):
    try:
        return float(s)
    except (TypeError, ValueError):
        return None


def build(results_path):
    launchers = tsv(HERE / "launchers.tsv")
    res = {r["slug"]: r for r in tsv(results_path)}
    data = {"meta": {"device": DASH, "android": DASH, "date": DASH}, "launchers": {}}
    any_res = next(iter(res.values()), None)
    if any_res:
        data["meta"] = {"device": any_res.get("device") or DASH, "android": any_res.get("android") or DASH, "date": any_res.get("date") or DASH}
    entries = [("sukkiri", "Sukkiri", dict(STATIC_SUKKIRI))] + [
        (r["slug"], r["name"], {"licence": r["licence"], "internet": "Yes" if r["internet"] == "yes" else "No",
                                 "trackers": "0", "version": r["version"], "apk_bytes": r["apk_bytes"]}) for r in launchers]
    for slug, name, st in entries:
        m = res.get(slug, {})
        pss = num(m.get("pss_kb_median"))
        apk = num(m.get("apk_bytes")) or num(st.get("apk_bytes"))
        inst = num(m.get("installed_kb"))
        cold = num(m.get("cold_start_ms_am")) or num(m.get("cold_start_ms_wall"))
        data["launchers"][slug] = {
            "name": name,
            "pss_mb": round(pss / 1024, 1) if pss else None,
            "pss_launch_mb": round(num(m.get("pss_kb_launch")) / 1024, 1) if num(m.get("pss_kb_launch")) else None,
            "apk_kb": round(apk / 1000) if apk else None,
            "installed_mb": round(inst / 1024, 1) if inst else None,
            "cold_ms": int(cold) if cold else None,
            "licence": st["licence"], "internet": st["internet"], "trackers": st["trackers"], "version": st["version"],
        }
    return data


def fmt(key, v):
    if v is None:
        return DASH
    if key == "pss_mb" or key == "installed_mb":
        return f"{v:.1f} MB"
    if key == "apk_kb":
        return f"{v / 1000:.1f} MB" if v >= 1000 else f"{v} KB"
    if key == "cold_ms":
        return f"{v} ms"
    return str(v)


def summary(slug, d):
    a, b = d["launchers"]["sukkiri"], d["launchers"].get(slug)
    if not b or a["pss_mb"] is None or b["pss_mb"] is None:
        return "Measurements have not been added yet."
    diff = b["pss_mb"] - a["pss_mb"]
    pct = abs(diff) / b["pss_mb"] * 100 if b["pss_mb"] else 0
    s = f"On the test phone, Sukkiri's settled memory use was {a['pss_mb']:.1f} MB and {b['name']}'s was {b['pss_mb']:.1f} MB. "
    if abs(diff) < 0.5:
        return s + "The difference is within normal run-to-run noise."
    return s + f"Sukkiri used {abs(diff):.1f} MB ({pct:.0f}%) {'less' if diff > 0 else 'more'}. One phone and one run, so read small gaps with care."


def main():
    results = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else HERE / "results.tsv"
    data = build(results)
    (SITE / "compare" / "data.json").write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    pat = re.compile(r'(<(\w+)[^>]*\bdata-k="([^"]+)"[^>]*>)(.*?)(</\2>)', re.S)

    def sub(m):
        key = m.group(3)
        head, _, field = key.partition(".")
        if head == "meta":
            val = data["meta"].get(field, DASH)
        elif field == "summary":
            val = summary(head, data)
        else:
            val = fmt(field, data["launchers"].get(head, {}).get(field))
        return m.group(1) + val + m.group(5)

    n = 0
    for p in [SITE / "index.html", *(SITE / "compare").glob("*.html"), *(SITE / "guides").glob("*.html")]:
        t = p.read_text(encoding="utf-8")
        t2 = pat.sub(sub, t)
        if t2 != t:
            p.write_text(t2, encoding="utf-8")
            n += 1
    print("data.json written; updated", n, "pages")


if __name__ == "__main__":
    main()
