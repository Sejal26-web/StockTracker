package com.stocktracker;

import java.time.LocalDate;
import java.util.*;

public class InputParser {

    public Map<String, StockRecord> indexByName(List<String[]> rows) {
        Map<String, StockRecord> map = new HashMap<>();
        if (rows == null || rows.isEmpty()) return map;
        String[] first = rows.get(0);
        boolean firstIsHeader = false;
        for (String cell : first) {
            String low = cell == null ? "" : cell.trim().toLowerCase();
            if (low.contains("stock") || low.contains("name") || low.contains("open") || low.contains("high") || low.contains("low") || low.contains("close") || low.contains("r1ba")) {
                firstIsHeader = true;
                break;
            }
        }
        Map<String,Integer> headerMap = null;
        int startIdx = 0;
        if (firstIsHeader) {
            headerMap = new HashMap<>();
            for (int i = 0; i < first.length; i++) headerMap.put(first[i].trim().toLowerCase(), i);
            startIdx = 1;
        }
        for (int i = startIdx; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row == null || row.length == 0) continue;
            String name = null;
            if (headerMap != null) {
                if (headerMap.containsKey("symbol")) name = row[headerMap.get("symbol")];
                else if (headerMap.containsKey("stock")) name = row[headerMap.get("stock")];
                else if (headerMap.containsKey("name")) name = row[headerMap.get("name")];
                else name = row[0];
            } else {
                name = row[0];
            }
            if (name == null) continue;
            name = name.trim();
            if (name.isEmpty()) continue;
            map.put(name.toUpperCase(), new StockRecord(name, row, headerMap));
        }
        return map;
    }

    public LocalDate extractDateFromHeader(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) return null;
        int limit = Math.min(6, rows.size());
        for (int i = 0; i < limit; i++) {
            String[] r = rows.get(i);
            if (r == null || r.length == 0) continue;
            String joined = String.join(" ", r).toLowerCase();
            if (joined.contains("last updated") || joined.contains("last update") || joined.contains("date")) {
                String[] tokens = joined.split("[^0-9/\\-]");
                for (String t : tokens) {
                    t = t.trim();
                    if (t.matches("\\d{4}-\\d{1,2}-\\d{1,2}")) {
                        return LocalDate.parse(t);
                    } else if (t.matches("\\d{1,2}/\\d{1,2}/\\d{4}")) {
                        String[] p = t.split("/");
                        return LocalDate.of(Integer.parseInt(p[2]), Integer.parseInt(p[1]), Integer.parseInt(p[0]));
                    }
                }
            }
        }
        return null;
    }
}
