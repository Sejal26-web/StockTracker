package com.stocktracker;

import java.util.Map;

public class StockRecord {
    private String name;
    private String[] cols;
    private Map<String,Integer> headerIndex;

    public StockRecord(String name, String[] cols, Map<String,Integer> headerIndex) {
        this.name = name;
        this.cols = cols == null ? new String[0] : cols;
        this.headerIndex = headerIndex;
    }

    public String getName() { return name; }
    public String get(int idx) {
        if (cols == null) return "";
        if (idx < 0 || idx >= cols.length) return "";
        return cols[idx];
    }

    public String getByHeader(String header) {
        if (headerIndex == null) return "";
        Integer idx = headerIndex.get(header.toLowerCase());
        if (idx == null) return "";
        return get(idx);
    }

    public double getDoubleByHeader(String header, double fallback) {
        String v = getByHeader(header);
        return CsvUtil.parseDoubleSafe(v, fallback);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(name);
        sb.append(": ");
        for (String c : cols) { sb.append(c).append("|"); }
        return sb.toString();
    }
}
