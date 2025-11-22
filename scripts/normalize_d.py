#!/usr/bin/env python3
# normalize_d.py
# Usage: python normalize_d.py ../input/d.csv ../data/normalized_d.csv

import csv, sys, re
from pathlib import Path

def is_stock_line(cols):
    if not cols: return False
    a = cols[0].strip()
    if a=="" or re.search(r'Last Updated|SCRIPS|DATE|Range', a, re.IGNORECASE): return False
    return bool(re.search(r'[A-Za-z]', a))

def extract_numbers(row):
    nums=[]
    for c in row:
        s = c.strip()
        if s=="" or s=="*": continue
        s2 = re.sub(r'[^\d.\-]','', s)
        if re.match(r'^[\d.\-]+$', s2): nums.append(s2)
    return nums

def parse_blocks(lines):
    i=0; n=len(lines); blocks=[]
    while i<n:
        row = lines[i]
        if not row:
            i+=1; continue
        if is_stock_line(row):
            stock = row[0].strip()
            # find OHLC row in next few lines
            oh=None; j=i+1
            while j < min(n, i+6):
                nr = lines[j]
                nums = extract_numbers(nr)
                if len(nums) >= 4:
                    oh = nr; break
                j+=1
            # collect range rows until next stock
            ranges=[]
            k = j+1 if oh else i+1
            while k<n:
                rr = lines[k]
                if not rr:
                    k+=1; continue
                if is_stock_line(rr): break
                nums = extract_numbers(rr)
                if nums: ranges.append(nums)
                k+=1
            blocks.append({"stock":stock, "oh":oh, "ranges":ranges})
            i=k
        else:
            i+=1
    return blocks

def block_to_row(b):
    d={}
    d['stock'] = b['stock']
    if b['oh']:
        nums = extract_numbers(b['oh'])
        d['open'] = nums[0] if len(nums)>0 else ""
        d['high'] = nums[1] if len(nums)>1 else ""
        d['low']  = nums[2] if len(nums)>2 else ""
        d['close']= nums[3] if len(nums)>3 else ""
    else:
        d['open']=d['high']=d['low']=d['close']=""

    # map up to 4 range lines to r1ba/r2sb/r3ba/r4sb
    for idx in range(4):
        key = f"range{idx+1}"
        vals = b['ranges'][idx] if idx < len(b['ranges']) else []
        d[f"r{idx+1}"] = vals[0] if vals else ""
        # uptar candidate (last numeric in first range)
    d['r1ba'] = d.get('r1','')
    d['r4sb'] = d.get('r4','')
    d['uptar_1'] = b['ranges'][0][-1] if b['ranges'] and b['ranges'][0] else ""
    d['downtar_1'] = b['ranges'][-1][-1] if b['ranges'] and b['ranges'][-1] else ""
    return d

def main(infile, outfile):
    p = Path(infile)
    if not p.exists():
        print("input not found:", infile); return
    lines=[]
    with open(p, newline='', encoding='utf-8', errors='ignore') as f:
        for row in csv.reader(f):
            row = [c.strip() for c in row]
            lines.append(row)
    blocks = parse_blocks(lines)
    rows = [block_to_row(b) for b in blocks]
    keys = ["stock","open","high","low","close","r1ba","r2sb","r3ba","r4sb","uptar_1","downtar_1"]
    Path(outfile).parent.mkdir(parents=True, exist_ok=True)
    with open(outfile, "w", newline='', encoding='utf-8') as f:
        w = csv.writer(f)
        w.writerow(keys)
        for r in rows:
            w.writerow([r.get(k,"") for k in keys])
    print("Wrote", outfile, "rows:", len(rows))

if __name__=="__main__":
    if len(sys.argv)<3:
        print("Usage: normalize_d.py input/d.csv data/normalized_d.csv"); sys.exit(1)
    main(sys.argv[1], sys.argv[2])
