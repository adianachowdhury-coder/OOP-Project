@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\fluxbank\*.java src\fluxbank\model\*.java src\fluxbank\data\*.java src\fluxbank\service\*.java src\fluxbank\ui\*.java
if errorlevel 1 (
  echo Build failed. Check that a JDK is installed and javac is on PATH.
  pause
  exit /b 1
)
java -cp out fluxbank.Main
if errorlevel 1 pause
