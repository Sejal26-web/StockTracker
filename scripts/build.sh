#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")/.."; pwd)"
echo "Building project..."
mkdir -p "$ROOT/out/classes"
javac -encoding UTF-8 -d "$ROOT/out/classes" "$ROOT/src/com/stocktracker/"*.java
jar cfe "$ROOT/StockTracker.jar" com.stocktracker.App -C "$ROOT/out/classes" .
echo "Built StockTracker.jar"
