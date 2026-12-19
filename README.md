# Department Course Timetable Management System

A Java console application that automatically creates a weekly course timetable for the department and reports scheduling conflicts.

## Team

| Name | GitHub |
|---|---|
| Elif Göndür | [@elifgondur](https://github.com/elifgondur) |
| Özge Özgen | [@ozgeozgn](https://github.com/ozgeozgn) |

## Demo Video

**[Watch the demo video (4:42)](https://drive.google.com/file/d/164Xt-6OnD2e9-X42CTqQQ-xsuMh_-DF5/view?usp=sharing)** (Google Drive, anyone with the link can view)

The video shows loading the input files, automatic timetable generation and how the scheduler checks the hard constraints, the Year 2 timetable, the unscheduled sessions, a classroom request email, saving the timetable to a file, and a manual change that is rejected (HC-02, HC-05) before a valid alternative is accepted.

## Requirements

- Java 17 or later
- External libraries: none

## How to Compile and Run

From the repository root:

    javac -encoding UTF-8 -d out src/*.java
    java -cp out Main

### Running in IntelliJ IDEA

1. Choose **File → Open** and select the repository folder.
2. If `src` is not shown in blue, right-click it and choose **Mark Directory as → Sources Root**.
3. Check that **File → Project Structure → SDK** is set to Java 17 or later.
4. Open `src/Main.java` and click the green **Run** button next to `main`.

The working directory must be the repository root so that the program can find the `data/` folder (this is IntelliJ's default).

## Input Files

| File | Format | Content |
|---|---|---|
| `data/courses.csv` | CSV | Courses and curriculum |
| `data/instructors.txt` | TXT | Instructor availability |
| `data/rooms.csv` | CSV | Rooms and laboratories |
| `data/constraints.txt` | TXT | Special scheduling requests |

The file formats are described in Section 5 of the SRS (`docs/requirements/SRS-final.pdf`). Save the files as UTF-8; a file saved as Windows-1254 (e.g. by Excel on Turkish Windows) is also read, with a warning.

## Using the Application

| Menu option | What it does |
|---|---|
| 1 | Load input data from the `data/` folder |
| 2 | Generate the timetable automatically |
| 3 | View the weekly timetable of a selected year group |
| 4 | View all scheduled sessions |
| 5 | View unscheduled sessions and warnings |
| 6 | Modify or remove an assignment |
| 7 | Generate a classroom request email for a NO ROOM session |
| 8 | Save the timetable to a file in `output/` |
| 0 | Exit |

Start with option 1; the other options need the loaded data.

## Outputs

Generated files are saved in `output/`:

- `timetable.csv` — all scheduled sessions, one line per session (FR-33)
- `classroom_request_<COURSE>.txt` — a classroom request email draft for a NO ROOM session, e.g. `classroom_request_SENG101.txt` (FR-41)

Unscheduled sessions and warnings are shown on the console (menu option 5).

The files in `output/` in the repository are sample outputs of the instructor's sample data (options 1, 2, 7 with SENG101-L, 8). With this data, option 2 ends with `SUMMARY  Total sessions: 10 | Scheduled: 7 | Unscheduled: 3 | Warnings: 0`.

## Repository Structure

    docs/Final-Project-Report.pdf   Final Project Report (all final documents in one file)
    docs/requirements/              SRS versions
    docs/design/                    SDD versions and diagram source files
    docs/testing/                   Test results
    docs/testing/test-data/         Input, menu input and console output of every test case
    docs/checkpoints/               Checkpoint reports
    docs/team-agreement.md          Team agreement
    data/                           Input files
    src/                            Java source code
    output/                         Generated timetables and emails

## Versions

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` | 07.11.2026 | Project skeleton and main menu |
| Code v2 | `code-v2` | 01.12.2026 | Input file processing and object management (option 1, Screen 2) |
| Code v3 | `code-v3` | 01.12.2026 | First automatic scheduling algorithm, HC-01 – HC-06 (option 2, Screen 3) |
| Code v4 | `code-v4` | 02.12.2026 | Working core scheduling with HC-07 and HC-09; timetable views and unscheduled sessions (options 3–5, Screens 4 and 5) |
| Code v5 | `code-v5` | 12.12.2026 | Special requests (HC-08 fixed times, required and preferred rooms), instructor preferences, soft-constraint warnings SC-01 – SC-04, modify / remove an assignment (option 6, Screen 6) |
| Code v6 | `code-v6` | 12.12.2026 | Classroom request email draft with a suggested time (option 7, Screen 7), saving the timetable to `output/timetable.csv` (option 8), fixes from testing |
| Final | `final` | 19.12.2026 | Final release: the code of `code-v6` with SRS-final, SDD-final, Test-Results (all 15 test cases pass), the Final Project Report and the demo video |

## Known Limitations

- All menu options (1–8) work.
- Classroom request emails are only saved as text files; the program does not send email.
- The program works with whole-hour slots between 09:00 and 17:00, Monday to Friday.
- The algorithm is first-fit without backtracking: a placed session is never moved, so a session may stay unscheduled although moving an earlier one would free a slot. The timetable is not guaranteed to be optimal.
- Rooms are tried in alphabetical order, not smallest first, so a small class can take a large room that a later course needs.
- Sessions are taken in the order of their course code (mandatory fixed times first), not by difficulty, so a large or highly constrained session may be processed late.
- When a session without a fixed time cannot be placed, the reason is the general "no slot and room satisfy all hard constraints" and does not name the rule (e.g. an instructor who is unavailable all week, TC-06).
- A preferred fixed time is tried before the instructor's preferred hours, so it can cause an SC-02 warning (TC-14).
- Option 6 moves or removes scheduled sessions only; a removed or unscheduled session can be placed again only by generating the timetable again (option 2).
- Soft constraints (e.g. instructor preferences) are applied when possible, not always; every violation is listed as a warning (option 5).

## Documents

- Demo video: see [Demo Video](#demo-video) above
- Final Project Report: `docs/Final-Project-Report.pdf` (SRS, SDD, class diagram, flowchart, algorithm and limitations, test results and sample outputs in one file)
- SRS: `docs/requirements/SRS-final.pdf` (earlier versions: SRS-v1, SRS-v2)
- SDD: `docs/design/SDD-final.pdf`, with `class-diagram-final` and `flowchart-final` (`.drawio` and `.png`)
- Test results: `docs/testing/Test-Results.pdf`; to repeat a test, see `docs/testing/test-data/README.md`
- Checkpoint reports: `docs/checkpoints/`
