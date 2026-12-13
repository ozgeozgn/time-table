# Test data for Test-Results.pdf

Every folder is one test from `docs/testing/Test-Results.pdf` (tag `code-v6`).

| File | Content |
|---|---|
| `data/` | the four input files used by the test |
| `input.txt` | the menu input, one line per entry |
| `console.txt` | the console output of the run |
| `output/` | files written by the program (options 7 and 8), if any |

TC-01, TC-07, TC-10, TC-11 and TC-13 use the instructor sample data (`data/` in the repository root).
TC-15 is the Checkpoint 2 "Run B" data. TC-12b is the second run of TC-12 (rooms.csv missing).

`defect-retests/BUG-xx/` repeats each defect of section 3 on `code-v5` (defect visible) and `code-v6` (fixed).
BUG-02 uses an instructors.txt saved as Windows-1254 on purpose.

To repeat a test, compile the code and run it from the test folder:

```
javac -encoding UTF-8 -d out src/*.java
cd docs/testing/test-data/TC-02
java -cp ../../../../out Main < input.txt
```
