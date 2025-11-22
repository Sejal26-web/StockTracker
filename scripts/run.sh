#!/usr/bin/env bash
ROOT="$(cd "$(dirname "$0")/.."; pwd)"
if [ ! -f "$ROOT/StockTracker.jar" ]; then
  echo "StockTracker.jar not found. Run build.sh first."
  exit 1
fi
INPUT_DIR="$ROOT/input"
OUTPUT_DIR="$ROOT/output"
if [ $# -ge 1 ]; then INPUT_DIR="$1"; fi
if [ $# -ge 2 ]; then OUTPUT_DIR="$2"; fi
java -jar "$ROOT/StockTracker.jar" "$INPUT_DIR" "$OUTPUT_DIR"
