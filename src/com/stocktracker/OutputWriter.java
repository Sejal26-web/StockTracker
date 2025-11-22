package com.stocktracker;

import java.io.*;
import java.util.*;

public class OutputWriter {
    private File base;

    public OutputWriter(File base) {
        this.base = base;
        if (!base.exists()) base.mkdirs();
    }

    public void writeTrendEdges(Set<String> items, String prefix) {
        try {
            File txt = new File(base, prefix + ".txt");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(txt), "UTF-8"))) {
                for (String s : items) { bw.write(s); bw.newLine(); }
            }
            File xls = new File(base, prefix + ".xls");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xls), "UTF-8"))) {
                for (String s : items) { bw.write(s + "\t"); bw.newLine(); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void writeCommon(Set<String> items) {
        writeTrendEdges(items, "common_trend_edge_stocks");
        try {
            File list = new File(base, "common_trend_edge_stocks_list.txt");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(list), "UTF-8"))) {
                for (String s : items) { bw.write(s); bw.newLine(); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void writePositional(List<String> buy, List<String> sell) {
        try {
            File btxt = new File(base, "buy_stocks_positional.txt");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(btxt), "UTF-8"))) {
                for (String s : buy) { bw.write(s); bw.newLine(); }
            }
            File stxt = new File(base, "sell_stocks_positional.txt");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(stxt), "UTF-8"))) {
                for (String s : sell) { bw.write(s); bw.newLine(); }
            }
            writeAsXls("buy_stocks_positional.xls", buy);
            writeAsXls("sell_stocks_positional.xls", sell);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void writeFolderedResults(Map<String, List<String>> foldered) {
        for (Map.Entry<String, List<String>> e : foldered.entrySet()) {
            String folder = e.getKey();
            List<String> items = e.getValue();
            File f = new File(base, folder);
            f.mkdirs();
            try {
                File txt = new File(f, "list.txt");
                try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(txt), "UTF-8"))) {
                    for (String s : items) { bw.write(s); bw.newLine(); }
                }
                File xls = new File(f, "list.xls");
                try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xls), "UTF-8"))) {
                    for (String s : items) { bw.write(s + "\t"); bw.newLine(); }
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    public void writeErrorLog(List<String> errors) {
        try {
            File f = new File(base, "error_log.txt");
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {
                for (String s : errors) { bw.write(s); bw.newLine(); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void writeAsXls(String name, List<String> items) {
        try {
            File f = new File(base, name);
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {
                for (String s : items) { bw.write(s + "\t"); bw.newLine(); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
