# Client Contract & Delay Penalty Portal

MindMatrix Industry Simulation, Track A | Client: Vanguard MedLogix | Version 1.0

## Business Problem
Vanguard MedLogix is a healthcare logistics company managing 40+ hospital supply contracts. Delivery delays and vendor penalty deductions were tracked manually in spreadsheets and emails, causing about 15% revenue loss and billing disputes with hospitals.

## What This Project Does
A Java console application that:

1. **Ingests delivery logs**: reads scheduled vs actual delivery records from a CSV file, or accepts them typed in through the menu.
2. **Calculates delay and penalty**: flags any delivery that arrives after its scheduled time and deducts a flat 5% of that delivery's payout.
3. **Produces a vendor payout statement and audit trail**: shows net payable per vendor and saves every calculation to `data/audit_trail.csv`, so the data survives a program restart.
4. **Protects against bad data**: duplicate delivery IDs, missing timestamps, and negative or non-numeric payouts are rejected with a reason, and the program keeps running.

## Technologies (3 only)
Java (standard library only), CSV files, Git. See `TECH_CHOICES.md` for the reasons behind these choices.

## Project Structure
```
MedLogixPortal/
├── data/
│   └── deliveries.csv          sample input data
├── src/medlogix/
│   ├── Main.java               console menu
│   ├── Delivery.java           one delivery record
│   ├── DeliveryIngestor.java   reads and validates records
│   ├── PenaltyCalculator.java  late check and 5% penalty
│   ├── AuditRecord.java        one saved calculation
│   ├── AuditTrail.java         saves and loads audit_trail.csv
│   └── PayoutReport.java       vendor payout statement
├── TECH_CHOICES.md
└── README.md
```

## Requirements
JDK 11 or newer (check with `java -version` and `javac -version`).

## How to Run
From the project root (the folder that contains `src` and `data`).

**Windows PowerShell** (compiled files go to the temp folder, not the project):
```powershell
$out = "$env:TEMP\medlogix_out"
javac -d $out (Get-ChildItem src\medlogix\*.java).FullName
java -cp $out medlogix.Main
```

**Mac / Linux:**
```bash
mkdir -p bin
javac -d bin src/medlogix/*.java
java -cp bin medlogix.Main
```

**VS Code:** install the Extension Pack for Java, open `src/medlogix/Main.java`, and click **Run** above `main`.

## Using the Menu
```
1. Add a delivery (type it in)
2. Load deliveries from CSV file
3. Show vendor payout report
4. Exit
```

Typed input asks for: delivery ID, vendor, scheduled time, actual time, and payout.
Time format is `yyyy-MM-dd HH:mm`, for example `2026-12-05 10:00`.

CSV format (`data/deliveries.csv`):
```
delivery_id,vendor,scheduled_time,actual_time,payout
D001,MediSupply Co,2026-12-01 09:00,2026-12-01 08:45,10000.00
```

## Example
A delivery scheduled at 11:00 and arriving at 13:30 with a payout of 25000:

- Penalty: 5% of 25000 = 1250.00
- Net payable: 23750.00

A delivery arriving on or before its scheduled time has no penalty.

## Edge Cases Handled
| Case | Result |
|---|---|
| Duplicate delivery ID | Rejected, including IDs saved in earlier runs |
| Missing scheduled or actual time | Rejected |
| Badly formatted time | Rejected |
| Negative payout | Rejected |
| Payout that is not a number | Rejected |
| Missing file | Message shown, no crash |

## Data Persistence
Every calculation is appended to `data/audit_trail.csv`. When the program starts, it loads this file, so closing and reopening the program keeps all results. To start fresh, delete that file.

## Notes
- Vendor names cannot contain commas because data is stored as CSV.
- Money is calculated with `BigDecimal` to avoid rounding errors.
