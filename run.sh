#!/bin/sh
# Compile and run Clash Royale 2D (macOS / Linux)
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/*.java || { echo "Compile failed - is the JDK installed?"; exit 1; }
java -cp out Main
