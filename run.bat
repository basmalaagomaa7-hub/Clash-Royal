@echo off
REM Compile and run Clash Royale 2D (Windows)
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
  echo Compile failed - is the JDK installed and javac on PATH?
  pause
  exit /b 1
)
java -cp out Main
