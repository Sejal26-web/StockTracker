@echo off
SET ROOT=%~dp0\..
SET INPUT=%ROOT%\input
SET DATA=%ROOT%\data
SET OUT=%ROOT%\out

python "%ROOT%\scripts\fetch_nse.py" "%INPUT%\stock_list.csv" "%DATA%\fetched_prices.csv"
python "%ROOT%\scripts\normalize_d.py" "%INPUT%\d.csv" "%DATA%\normalized_d.csv"
python "%ROOT%\scripts\detect_breaks.py" "%DATA%\fetched_prices.csv" "%DATA%\normalized_d.csv" "%DATA%\alerts.csv"
python "%ROOT%\scripts\send_telegram.py" "%DATA%\alerts.csv"

REM optionally run Java engine if you want
if exist "%ROOT%\StockTracker.jar" (
  java -jar "%ROOT%\StockTracker.jar" "%INPUT%" "%OUT%"
)
pause
