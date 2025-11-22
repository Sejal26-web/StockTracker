#!/usr/bin/env python3
# send_telegram.py
# Environment variables required: TELEGRAM_BOT_TOKEN, TELEGRAM_CHAT_ID
# Usage: python send_telegram.py data/alerts.csv

import os, csv, sys, requests

TOKEN = os.environ.get("TELEGRAM_BOT_TOKEN")
CHAT  = os.environ.get("TELEGRAM_CHAT_ID")
if not TOKEN or not CHAT:
    print("Set TELEGRAM_BOT_TOKEN and TELEGRAM_CHAT_ID env vars"); sys.exit(1)

def load(fn):
    rows=[]
    with open(fn, newline='', encoding='utf-8') as f:
        r = csv.reader(f); next(r,None)
        for row in r:
            rows.append(row)
    return rows

def send(text):
    url = f"https://api.telegram.org/bot{TOKEN}/sendMessage"
    payload = {"chat_id": CHAT, "text": text}
    r = requests.post(url, data=payload, timeout=15)
    return r.status_code==200

def main(fn):
    alerts = load(fn)
    if not alerts:
        print("No alerts")
        return
    lines = [f"{s}: {t} - {m}" for s,t,m in alerts]
    # chunk into groups of 20 to avoid very long messages
    for i in range(0, len(lines), 20):
        chunk = "\n".join(lines[i:i+20])
        print("Sending chunk:", chunk[:80], "...")
        ok = send(chunk)
        if not ok:
            print("Failed to send chunk")
            return
    print("Sent", len(lines), "alerts")

if __name__=="__main__":
    if len(sys.argv)<2:
        print("Usage: send_telegram.py alerts.csv"); sys.exit(1)
    main(sys.argv[1])
