#!/usr/bin/env bash
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
INPUT="$ROOT/input"
DATA="$ROOT/data"
OUT="$ROOT/out"

python3 "$ROOT/scripts/fetch_nse.py" "$INPUT/stock_list.csv" "$DATA/fetched_prices.csv"
python3 "$ROOT/scripts/normalize_d.py" "$INPUT/d.csv" "$DATA/normalized_d.csv"
python3 "$ROOT/scripts/detect_breaks.py" "$DATA/fetched_prices.csv" "$DATA/normalized_d.csv" "$DATA/alerts.csv"
python3 "$ROOT/scripts/send_telegram.py" "$DATA/alerts.csv"

if [ -f "$ROOT/StockTracker.jar" ]; then
  java -jar "$ROOT/StockTracker.jar" "$INPUT" "$OUT"
fi
