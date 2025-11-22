@echo off
echo Building StockTracker...

REM Set paths
set SRC_DIR=..\src
set BIN_DIR=..\bin

REM Remove old class files
if exist %BIN_DIR% (
    rmdir /s /q %BIN_DIR%
)
mkdir %BIN_DIR%

REM Compile all Java files
javac -d %BIN_DIR% %SRC_DIR%\com\stocktracker\*.java

REM Create the JAR file
cd %BIN_DIR%
jar cfe ..\StockTracker.jar com.stocktracker.Main com\stocktracker\*.class

echo Build complete: StockTracker.jar created
pause
