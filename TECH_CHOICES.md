# Why I Chose This

**Core technologies (max 3):** Java, CSV files, Git.

## (a) Why CSV for storage
CSV is plain text, opens in Excel, and needs no database setup. The client already tracks deliveries in spreadsheets, so the input and the audit trail are in a format their team can read and check directly.

## (b) One alternative I considered and skipped
SQLite/JDBC. It is more robust, but it adds a library and setup that Version 1.0 does not need.

## (c) What breaks if daily data grows 10x
The program reads the whole audit file into memory and scans lists for duplicate IDs, so it will slow down and use more memory. At that size I would move to a database with an index on delivery_id and process records in batches.
