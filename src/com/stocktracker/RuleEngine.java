package com.stocktracker;

import java.util.*;

public class RuleEngine {

    public static class Result {
        public Set<String> speedEdges = new TreeSet<>();
        public Set<String> midEdges = new TreeSet<>();
        public Set<String> longEdges = new TreeSet<>();
        public Set<String> commonTrends = new TreeSet<>();
        public List<String> buyPositional = new ArrayList<>();
        public List<String> sellPositional = new ArrayList<>();
        public Map<String, List<String>> foldered = new TreeMap<>();
        public List<String> errorLog = new ArrayList<>();
    }

    public Result evaluate(List<String> stockList,
                           Map<String, StockRecord> dIndex,
                           Map<String, StockRecord> dOldIndex,
                           Map<String, StockRecord> sIndex,
                           Map<String, StockRecord> mIndex,
                           Map<String, StockRecord> lIndex) {

        Result res = new Result();

        for (String stockNameRaw : stockList) {
            if (stockNameRaw == null) continue;
            String stock = stockNameRaw.trim();
            if (stock.isEmpty()) continue;
            String key = stock.toUpperCase();

            StockRecord d = dIndex.get(key);
            if (d == null) {
                res.errorLog.add("Stock not in d.csv: " + stock);
                continue;
            }

            boolean speedBuy = detectBuySignal(sIndex.get(key));
            boolean midBuy = detectBuySignal(mIndex.get(key));
            boolean longBuy = detectBuySignal(lIndex.get(key));

            boolean speedEdge = detectTrendEdge(sIndex.get(key));
            boolean midEdge = detectTrendEdge(mIndex.get(key));
            boolean longEdge = detectTrendEdge(lIndex.get(key));

            if (speedEdge) res.speedEdges.add(stock);
            if (midEdge) res.midEdges.add(stock);
            if (longEdge) res.longEdges.add(stock);

            StockRecord dOld = dOldIndex.get(key);
            if (dOld != null) {
                double prevR1ba = dOld.getDoubleByHeader("r1ba", Double.NaN);
                double prevR4sb = dOld.getDoubleByHeader("r4sb", Double.NaN);
                double todayOpen = d.getDoubleByHeader("open", Double.NaN);
                double todayHigh = d.getDoubleByHeader("high", Double.NaN);
                double todayLow = d.getDoubleByHeader("low", Double.NaN);
                double todayClose = d.getDoubleByHeader("close", Double.NaN);

                if (!Double.isNaN(prevR1ba)) {
                    if (todayOpen > prevR1ba || todayHigh > prevR1ba || todayClose > prevR1ba || todayLow > prevR1ba) {
                        res.buyPositional.add(stock + " | crossed above " + prevR1ba);
                        addToFolder(res.foldered, "positional/buy", stock);
                    }
                }
                if (!Double.isNaN(prevR4sb)) {
                    if (todayOpen < prevR4sb || todayLow < prevR4sb || todayClose < prevR4sb || todayHigh < prevR4sb) {
                        res.sellPositional.add(stock + " | crossed below " + prevR4sb);
                        addToFolder(res.foldered, "positional/sell", stock);
                    }
                }
            }

            if (speedBuy && midBuy && longBuy && speedEdge && midEdge && longEdge) {
                addToFolder(res.foldered, "daily_up/new_buy", stock);
            } else {
                if (speedBuy || midBuy || longBuy) addToFolder(res.foldered, "daily_up/between_ba_sb", stock);
            }

            if (!speedBuy && !midBuy && !longBuy && !speedEdge && !midEdge && !longEdge) {
                addToFolder(res.foldered, "sell_re_entry/high_touched_signal_or_trend", stock);
            }

            if (dOld != null) {
                double uptar_prev = dOld.getDoubleByHeader("uptar_1", Double.NaN);
                double downtar_prev = dOld.getDoubleByHeader("downtar_1", Double.NaN);
                double todayHigh = d.getDoubleByHeader("high", Double.NaN);
                double todayLow = d.getDoubleByHeader("low", Double.NaN);
                if (!Double.isNaN(uptar_prev) && todayHigh >= uptar_prev) addToFolder(res.foldered, "dmbots/up", stock);
                if (!Double.isNaN(downtar_prev) && todayLow <= downtar_prev) addToFolder(res.foldered, "dmbots/down", stock);
            }

            double r1ba = d.getDoubleByHeader("r1ba", Double.NaN);
            double r2sb = d.getDoubleByHeader("r2sb", Double.NaN);
            double r3ba = d.getDoubleByHeader("r3ba", Double.NaN);
            double r4sb = d.getDoubleByHeader("r4sb", Double.NaN);
            double close = d.getDoubleByHeader("close", Double.NaN);
            double high = d.getDoubleByHeader("high", Double.NaN);
            double low = d.getDoubleByHeader("low", Double.NaN);

            if (!Double.isNaN(r1ba) && !Double.isNaN(r2sb)) {
                if (close >= r1ba && close <= r2sb) addToFolder(res.foldered, "between_ba_sb/signal/best", stock);
            }
            if (!Double.isNaN(r3ba) && !Double.isNaN(r4sb)) {
                if (close >= r3ba && close <= r4sb) addToFolder(res.foldered, "between_ba_sb/signal/good", stock);
            }
        }

        Set<String> common = new TreeSet<>(res.speedEdges);
        common.retainAll(res.midEdges);
        common.retainAll(res.longEdges);
        res.commonTrends.addAll(common);

        return res;
    }

    private boolean detectBuySignal(StockRecord rec) {
        if (rec == null) return false;
        String sig = rec.getByHeader("signal");
        if (sig == null || sig.isEmpty()) sig = rec.get(1); // fallback
        if (sig == null) return false;
        sig = sig.trim().toLowerCase();
        return sig.startsWith("buy") || sig.equals("b") || sig.equals("1") || sig.contains("up");
    }

    private boolean detectTrendEdge(StockRecord rec) {
        if (rec == null) return false;
        String trend = rec.getByHeader("trend");
        if (trend == null || trend.isEmpty()) trend = rec.get(10);
        if (trend == null) return false;
        trend = trend.trim().toLowerCase();
        try {
            double v = Double.parseDouble(trend.replaceAll("[^0-9.-]",""));
            return v > 0;
        } catch (Exception e) {
            return trend.contains("up") || trend.contains("buy");
        }
    }

    private void addToFolder(Map<String, List<String>> foldered, String folder, String stock) {
        foldered.computeIfAbsent(folder, k -> new ArrayList<>()).add(stock);
    }
}
