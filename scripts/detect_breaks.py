#!/usr/bin/env python3
# detect_breaks.py
# Usage: python detect_breaks.py data/fetched_prices.csv data/normalized_d.csv data/alerts.csv

import csv, sys
from pathlib import Path

def read_norm(fn):
    d = {}
    with open(fn, newline='', encoding='utf-8') as f:
        r = csv.DictReader(f)
        for row in r:
            key = row['stock'].upper().split("-")[0]
            d[key] = row
    return d

def read_fetched(fn):
    d = {}
    with open(fn, newline='', encoding='utf-8') as f:
        r = csv.DictReader(f)
        for row in r:
            d[row['symbol'].upper()] = row
    return d

def main(fetched, norm, out):
    n = read_norm(norm)
    f = read_fetched(fetched)
    alerts=[]
    for sym, rec in f.items():
        nr = n.get(sym)
        if not nr: continue
        try:
            high = float(rec.get('high') or 0)
            low  = float(rec.get('low') or 0)
        except:
            continue
        def tofloat(x):
            try: return float(x)
            except: return 0.0
        r1 = tofloat(nr.get('r1ba'))
        r4 = tofloat(nr.get('r4sb'))
        if r1 and high > r1:
            alerts.append((sym, "BREAKOUT", f"High {high} > R1BA {r1}"))
        if r4 and low < r4:
            alerts.append((sym, "BREAKDOWN", f"Low {low} < R4SB {r4}"))
    Path(out).parent.mkdir(parents=True, exist_ok=True)
    with open(out, "w", newline='', encoding='utf-8') as f:
        w = csv.writer(f)
        w.writerow(["symbol","type","message"])
        for a in alerts: w.writerow(a)
    print("alerts:", len(alerts))

if __name__=="__main__":
    if len(sys.argv)<4:
        print("Usage: detect_breaks.py fetched normalized alerts.csv"); sys.exit(1)
    main(sys.argv[1], sys.argv[2], sys.argv[3])
