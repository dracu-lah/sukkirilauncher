#!/usr/bin/env python3
"""Median per launcher over several measure.sh outputs. Usage: combine.py run1.tsv run2.tsv ... [-o results.tsv]"""
import csv, statistics, sys, pathlib
args = sys.argv[1:]
out = pathlib.Path(__file__).with_name("results.tsv")
if "-o" in args:
    i = args.index("-o"); out = pathlib.Path(args[i + 1]); del args[i:i + 2]
runs = [list(csv.DictReader(open(a, encoding="utf-8"), delimiter="\t")) for a in args]
fields = list(runs[0][0].keys())
num = {"pss_kb_1", "pss_kb_2", "pss_kb_3", "pss_kb_median", "cold_start_ms_am", "cold_start_ms_wall", "pss_kb_launch"}
rows = {}
for run in runs:
    for r in run:
        rows.setdefault(r["slug"], []).append(r)
with open(out, "w", encoding="utf-8", newline="") as f:
    w = csv.writer(f, delimiter="\t", lineterminator="\n")
    w.writerow(fields)
    for slug, rs in rows.items():
        o = dict(rs[-1])
        for k in num:
            v = [float(r[k]) for r in rs if r.get(k)]
            if v: o[k] = str(int(statistics.median(v)))
        w.writerow([o[k] for k in fields])
print("wrote", out, "from", len(runs), "runs")
