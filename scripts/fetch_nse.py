#!/usr/bin/env python3
# fetch_nse.py
# Usage: python fetch_nse.py ../input/stock_list.csv ../data/fetched_prices.csv

import requests, time, csv, sys
from pathlib import Path

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
    "Accept": "application/json, text/plain, */*",
    "Accept-Language": "en-US,en;q=0.9",
    "Referer": "https://www.nseindia.com/",
}

def fetch_symbol(sym):
    url = "https://www.nseindia.com/api/quote-equity"
    s = requests.Session()
    s.headers.update(HEADERS)
    # required to get cookies
    s.get("https://www.nseindia.com", timeout=10)
    r = s.get(url, params={"symbol": sym}, timeout=10)
    if r.status_code != 200:
        raise RuntimeError(f"HTTP {r.status_code}")
    j = r.json()
    p = j.get("priceInfo", {})
    return {
        "symbol": sym,
        "open": p.get("open",""),
        "high": p.get("intraDayHighLow", {}).get("max","") or p.get("dayHigh",""),
        "low": p.get("intraDayHighLow", {}).get("min","") or p.get("dayLow",""),
        "close": p.get("lastPrice",""),
        "volume": p.get("totalTradedVolume",""),
        "lastUpdate": j.get("metadata",{}).get("lastUpdateTime","")
    }

def main(stocklist, outcsv):
    p = Path(stocklist)
    if not p.exists():
        print("stock list not found:", stocklist); return
    syms=[]
    with open(p, newline='', encoding='utf-8') as f:
        for row in csv.reader(f):
            if not row: continue
            v = row[0].strip()
            if v=="" or v.lower() in ("stock","symbol","scrips"): continue
            syms.append(v.split("-")[0].strip().upper())

    results=[]
    for i,s in enumerate(syms):
        try:
            print(f"Fetching {s} ({i+1}/{len(syms)})")
            rec = fetch_symbol(s)
            results.append(rec)
        except Exception as e:
            print("Err",s, e)
        time.sleep(1.5)   # polite delay

    Path(outcsv).parent.mkdir(parents=True, exist_ok=True)
    with open(outcsv, "w", newline='', encoding='utf-8') as f:
        w = csv.writer(f)
        w.writerow(["symbol","open","high","low","close","volume","lastUpdate"])
        for r in results:
            w.writerow([r["symbol"], r["open"], r["high"], r["low"], r["close"], r["volume"], r["lastUpdate"]])
    print("Wrote", outcsv)

if __name__=="__main__":
    if len(sys.argv)<3:
        print("Usage: fetch_nse.py stock_list.csv out/fetched_prices.csv"); sys.exit(1)
    main(sys.argv[1], sys.argv[2])
