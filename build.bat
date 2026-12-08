@echo off
if not exist out mkdir out
if not exist dist mkdir dist
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
echo Main-Class: hostel.Main> manifest.txt
jar cfm dist\HRAS.jar manifest.txt -C out .
echo Built dist\HRAS.jar
