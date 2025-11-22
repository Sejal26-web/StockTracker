StockTracker - Clean output implementation (Java 8, no external libs)

How to use:
1) Place input files into the input/ folder:
   - d.csv
   - d_old.csv
   - s.csv
   - m.csv
   - l.csv
   - stock_list.txt

2) Build:
   Run the build script (Linux/mac) ./scripts/build.sh
   Or compile manually:
     javac -encoding UTF-8 -d out/classes src/com/stocktracker/*.java
     jar cfe StockTracker.jar com.stocktracker.App -C out/classes .

3) Run:
   java -jar StockTracker.jar input output
   This will create output/output_<YYYY-MM-DD>/ with multiple files and folders.

Notes:
- CSV files should be UTF-8 encoded. If coming from Excel, save as CSV UTF-8.
- The program reads headers if present. Stock names are matched case-insensitive.
- Error log written to output/<date>/error_log.txt
