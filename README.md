# MediTrack — Clinic & Appointment Management System

A console-based clinic management system written in Core Java 17. It has no external dependencies.

## Features
- CRUD for doctors and patients
- Book, view, and cancel appointments (`AppointmentStatus` enum)
- Billing with tax (18%), a Factory, and Strategy discounts (Standard / Follow-up / Senior citizen)
- Dynamic keyword search, plus overloaded patient search (ID / name / age range)
- AI: rule-based specialization and doctor recommendation from symptoms, and free-slot suggestions
- Streams analytics: average fee, doctors per specialization, appointments per doctor and per status
- CSV persistence with a serialization backup, loaded with `--loadData`
- Observer notifications and TimerTask reminders

## Project structure
```
src/main/java/com/airtribe/meditrack/
├── Main.java
├── constants/Constants.java
├── entity/       MedicalEntity, Person, Doctor, Patient, Appointment, Bill, BillSummary,
│                 Specialization, AppointmentStatus
├── service/      DoctorService, PatientService, AppointmentService
├── util/         Validator, DateUtil, CSVUtil, IdGenerator, AppConfig, DataStore, AIHelper
├── exception/    AppointmentNotFoundException, InvalidDataException
├── interfaces/   Searchable, Payable     ("interface" is a reserved keyword)
└── test/TestRunner.java
docs/  JVM_Report.md, Setup_Instructions.md, Design_Decisions.md
```

## Build & run
```bash
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.meditrack.Main              # fresh start
java -cp out com.airtribe.meditrack.Main --loadData   # load data/*.csv
java -cp out com.airtribe.meditrack.test.TestRunner   # manual tests
javadoc -d docs/javadoc -sourcepath src/main/java -subpackages com.airtribe.meditrack   # JavaDoc HTML
```
For PowerShell, compile with `javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`.

Use option **17 (Save Data)** to write the data to `data/`.

## Sample run
```
Initializing MediTrack v1.0.0...
===== MediTrack =====
 1. Add Doctor          2. List Doctors ...
Choice: 11
Doctor ID: 1
Patient ID: 1
Date & time (yyyy-MM-dd HH:mm): 2026-12-20 10:00
Reason: chest pain
  [NOTIFY] CONFIRMED: appointment #1 for Ravi Kumar at 2026-12-20 10:00
Booked: [Appointment #1] 2026-12-20 10:00 | Dr. Asha Rao (CARDIOLOGIST) | Patient Ravi Kumar | CONFIRMED | chest pain
Choice: 14
Appointment ID: 1
Bill types: [STANDARD, FOLLOW_UP, SENIOR_CITIZEN]
Type: SENIOR_CITIZEN
Applying senior citizen discount (20%)...
---------- BILL #1 (SENIOR_CITIZEN) ----------
Appointment : 1
Patient     : Ravi Kumar
Base        :    1000.00
Discount    :     200.00
Tax         :     144.00
TOTAL       :     944.00
------------------------------------
Choice: 16
Average consultation fee: 1000.00
Doctors per specialization: {CARDIOLOGIST=1}
Appointments per doctor: {Asha Rao=1}
Appointments by status: {COMPLETED=1}
```

## Test output
```
[PASS] Doctor CRUD
...
[PASS] Primitive casting

Passed: 16, Failed: 0
```
