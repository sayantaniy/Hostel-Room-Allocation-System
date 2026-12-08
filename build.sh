#!/bin/sh
# Compiles the project and creates dist/HRAS.jar  (needs JDK 11+)
set -e
mkdir -p out dist
javac -d out $(find src -name "*.java")
printf "Main-Class: hostel.Main\n" > manifest.txt
jar cfm dist/HRAS.jar manifest.txt -C out .
echo "Built dist/HRAS.jar"
