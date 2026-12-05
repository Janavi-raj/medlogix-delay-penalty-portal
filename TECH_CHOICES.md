# Why I Chose This

**Core technologies (3 only):** Java, CSV files, Git.

## Why Java
Java is the language I know best, so I can explain every line of the code in the interview. It is also widely used for business and enterprise systems, which fits a client like Vanguard MedLogix. The standard library already has what this project needs (file reading, date and time handling, and BigDecimal for exact money calculations), so I did not need any external libraries.

## (a) Why I picked CSV for storage
CSV is plain text, opens directly in Excel, and needs no database setup. MedLogix already tracks deliveries in spreadsheets, so their team can read and check both the input data and the audit trail without any special tool. It is also simple to append one row for every calculation, which gives a clear audit record.

## (b) One alternative I considered and skipped
SQLite with JDBC. It is more robust and handles large data better, but it needs an extra library and setup that Version 1.0 does not require. For the current data size, CSV is simpler and easier to demonstrate.

## (c) What breaks if daily data grows 10x
The program loads the whole audit file into memory at startup and checks every new delivery ID against it. With 10x more data, startup would get slower and memory use would grow, and a single large CSV would be harder to manage. At that size I would move to a database with an index on delivery ID, and process new records in batches instead of loading everything.

## Why Git
Small, clear commits (feat, fix, docs) show how the code was built step by step, so I can walk an interviewer through how it evolved.