package com.stocktracker;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class App {
    public static void main(String[] args) {
        try {
            String inputFolder = "input";
            String outputFolder = "output";
            if (args.length >= 1) inputFolder = args[0];
            if (args.length >= 2) outputFolder = args[1];

            System.out.println("StockTracker starting...");
            System.out.println("Input folder: " + inputFolder);
            System.out.println("Output base: " + outputFolder);

            File in = new File(inputFolder);
            if (!in.exists() || !in.isDirectory()) {
                System.err.println("Input folder not found: " + in.getAbsolutePath());
                return;
            }

            // read stock list
            File stockListFile = new File(in, "stock_list.txt");
            List<String> stockList = CsvUtil.readLines(stockListFile);

            // read CSVs
            List<String[]> dRows = CsvUtil.readCsv(new File(in, "d.csv"));
            List<String[]> dOldRows = CsvUtil.readCsv(new File(in, "d_old.csv"));
            List<String[]> sRows = CsvUtil.readCsv(new File(in, "s.csv"));
            List<String[]> mRows = CsvUtil.readCsv(new File(in, "m.csv"));
            List<String[]> lRows = CsvUtil.readCsv(new File(in, "l.csv"));

            // parse to maps by stock name
            InputParser parser = new InputParser();
            Map<String, StockRecord> dIndex = parser.indexByName(dRows);
            Map<String, StockRecord> dOldIndex = parser.indexByName(dOldRows);
            Map<String, StockRecord> sIndex = parser.indexByName(sRows);
            Map<String, StockRecord> mIndex = parser.indexByName(mRows);
            Map<String, StockRecord> lIndex = parser.indexByName(lRows);

            // compute run date: try to extract from d.csv header, else today
            LocalDate runDate = parser.extractDateFromHeader(dRows);
            if (runDate == null) runDate = LocalDate.now();
            String dateStr = runDate.format(DateTimeFormatter.ISO_DATE);
            File outBase = new File(outputFolder, "output_" + dateStr);
            outBase.mkdirs();

            // create rule engine and evaluate
            RuleEngine engine = new RuleEngine();
            RuleEngine.Result result = engine.evaluate(stockList, dIndex, dOldIndex, sIndex, mIndex, lIndex);

            // write outputs
            OutputWriter writer = new OutputWriter(outBase);
            writer.writeTrendEdges(result.speedEdges, "speed_trend_edge");
            writer.writeTrendEdges(result.midEdges, "mid_trend_edge");
            writer.writeTrendEdges(result.longEdges, "long_trend_edge");
            writer.writeCommon(result.commonTrends);
            writer.writePositional(result.buyPositional, result.sellPositional);
            writer.writeFolderedResults(result.foldered);

            if (!result.errorLog.isEmpty()) {
                writer.writeErrorLog(result.errorLog);
            }

            System.out.println("Run complete. Outputs in: " + outBase.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
