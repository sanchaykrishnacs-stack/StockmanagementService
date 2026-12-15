# Stock Movement Service

Java Developer Internship, Task 02: Implement stock movements.
Author: sanchaykrishna C S | Date: 15.12.2026

All data in this project is synthetic practice data. It contains no real customer
or student records, passwords or API keys.

## Purpose
This service applies inbound ("in") and outbound ("out") stock movements without
ever allowing a negative balance.

## Tools
- Java 17 or newer (tested with the JDK in Eclipse)
- Eclipse IDE
- No external libraries

## Project structure
```
src/com/warehouse/Movement.java          reads and validates one CSV line
src/com/warehouse/MovementService.java   applies movements, holds balances
src/com/warehouse/Main.java              reads the CSV, writes output files
src/com/warehouse/ValidationTests.java   runs the 3 validation cases
data/practice-data.csv                   input: 24 movements, 5 fields
data/data-dictionary.csv                 field descriptions
output/                                  generated results
```

## Steps to run
1. In Eclipse, open File > Import > Existing Projects into Workspace and select this folder.
2. Right-click Main.java > Run As > Java Application.
3. Right-click ValidationTests.java > Run As > Java Application.
4. Select the project and press F5 to refresh. The results appear in the `output` folder.

## Input fields
| Field | Description |
|---|---|
| movement_id | Unique text identifier, kept as text |
| sku | Product code, kept as text |
| direction | `in` adds stock, `out` removes stock |
| quantity | Whole number of units, greater than 0 |
| warehouse | Warehouse code (WH-A or WH-B) |

## Output files
| File | Content |
|---|---|
| output/movement-results.csv | APPLIED or REJECTED for each movement, with the reason |
| output/balances.csv | Final balance for each SKU and warehouse |
| output/validation-results.csv | Expected and observed results of the 3 tests |
| output/run-log.txt, output/test-log.txt | Console output saved as evidence |

## Rules and assumptions
- No output from the previous task was available, so every balance starts at 0.
- Balances are kept separately for each SKU and warehouse.
- Movements are processed in file order.
- An outbound movement larger than the available balance is rejected completely. No partial shipment is made.
- Missing or invalid values are rejected and never replaced with defaults.
- A movement_id can be applied only once.

## Results on practice-data.csv
17 movements applied and 7 rejected. All 7 rejections are outbound movements
where the available stock was 0 (MOVEMENT-0002, 0005, 0008, 0010, 0013, 0018, 0020).
No balance is negative.

## Validation cases
| ID | Case | Expected | Observed | Result |
|---|---|---|---|---|
| T01 | Normal input (in 10, out 4) | balance = 6 | balance = 6 | PASS |
| T02 | Missing quantity | Rejected: Missing value: quantity | Rejected: Missing value: quantity | PASS |
| T03 | Outbound 7 with balance 6 | Rejected: Insufficient stock, balance stays 6 | Rejected: Insufficient stock, balance stays 6 | PASS |

Evidence: output/test-log.txt and the console screenshots in the `docs` folder.
An empty input file was also tested. The program prints a message and stops without crashing.

## Limitations
- Balances are kept in memory only. There is no database, API or multi-user support.
- The CSV reader is simple. Quoted fields and commas inside values are not supported.
- Tests are a plain Java class, not JUnit.
- mock-input.json is not read. The CSV is the only input.
- Starting stock is 0, so many outbound movements in the sample data are rejected.

## Changes made
Only new code and output files were added. The original input files were not modified.