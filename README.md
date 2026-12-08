# Hostel Room Allocation System (HRAS)

Java Swing desktop application for hostel wardens to manage students, rooms and room allocation.
Course: PCC-CS593 OOP & Java Lab - Individual Mini-Project.

## Requirements
- JDK 11 or later (tested on JDK 21)

## Run
    java -jar dist/HRAS.jar

Run it from the project folder; a `data/` folder is created next to where you start it.

## Build from source
    ./build.sh          (Linux/macOS)
    build.bat           (Windows)

## Login (first run)
Username `warden`, password `warden123`. Passwords are stored as SHA-256 hashes in `data/users.csv`.

## Features
- Add / update / delete / search students (with validation)
- Add / delete rooms (Single, Double, Triple) in Boys or Girls blocks
- Allocate, auto-allocate (by block or preferred type), transfer and vacate
- Rules: block must match gender, no double allocation, no over-capacity
- Occupancy report with export to .txt
- Data saved automatically in CSV files (students.csv, rooms.csv, allocations.csv)

## Project structure
    src/hostel/model      Person, Student, Room (+Single/Double/Triple), Allocation, Reportable
    src/hostel/exception  HostelException and subclasses
    src/hostel/service    HostelService (logic), AuthService
    src/hostel/storage    FileStorage (CSV)
    src/hostel/util       Validator
    src/hostel/ui         LoginDialog, MainFrame (Swing)
    test/                 ServiceLogicTest (console test of the logic layer)

## Run the logic tests
    javac -cp out -d out test/ServiceLogicTest.java
    java -cp out ServiceLogicTest
