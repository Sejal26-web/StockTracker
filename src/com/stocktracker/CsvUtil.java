package com.stocktracker;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvUtil {
    public static List<String[]> readCsv(File f) {
        List<String[]> rows = new ArrayList<>();
        if (f == null || !f.exists()) return rows;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(parseLine(line));
            }
        } catch (Exception e) {
            System.err.println("CSV read error: " + f.getAbsolutePath() + " -> " + e.getMessage());
        }
        return rows;
    }

    public static String[] parseLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i+1 < line.length() && line.charAt(i+1) == '"') {
                    cur.append('"'); i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[out.size()]);
    }

    public static List<String> readLines(File f) {
        List<String> lines = new ArrayList<>();
        if (f == null || !f.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
            String l;
            while ((l = br.readLine()) != null) {
                l = l.trim();
                if (!l.isEmpty()) lines.add(l);
            }
        } catch (Exception e) {
            System.err.println("Read lines error: " + e.getMessage());
        }
        return lines;
    }

    public static double parseDoubleSafe(String s, double fallback) {
        if (s == null) return fallback;
        s = s.trim().replaceAll("[^0-9.\\-]","");
        if (s.isEmpty()) return fallback;
        try { return Double.parseDouble(s); } catch (Exception e) { return fallback; }
    }
}
