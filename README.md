# Department Course Timetable Management System

A Java console application that automatically creates a weekly course timetable for the department and reports scheduling conflicts.

## Team

| Name | GitHub |
|---|---|
| Elif Göndür | [@elifgondur](https://github.com/elifgondur) |
| Özge Özgen | [@ozgeozgn](https://github.com/ozgeozgn) |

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

The file formats are described in Section 5 of the SRS.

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
- `classroom_request_<COURSE>.txt` — a classroom request email draft for a NO ROOM session, e.g. `classroom_request_SENG201.txt` (FR-41)

Unscheduled sessions and warnings are shown on the console (menu option 5).

## Repository Structure

    docs/requirements/        SRS versions
    docs/design/              SDD versions and diagram source files
    docs/testing/             Test results
    docs/checkpoints/         Checkpoint reports
    docs/team-agreement.md    Team agreement
    data/                     Input files
    src/                      Java source code
    output/                   Generated timetables and emails

## Versions

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` | 07.11.2026 | Project skeleton and main menu |
| Code v2 | `code-v2` | 01.12.2026 | Input file processing and object management (option 1, Screen 2) |
| Code v3 | `code-v3` | 01.12.2026 | First automatic scheduling algorithm, HC-01 – HC-06 (option 2, Screen 3) |
| Code v4 | `code-v4` | 02.12.2026 | Working core scheduling with HC-07 and HC-09; timetable views and unscheduled sessions (options 3–5, Screens 4 and 5) |
| Code v5 | `code-v5` | 12.12.2026 | Special requests (HC-08 fixed times, required and preferred rooms), instructor preferences, soft-constraint warnings SC-01 – SC-04, modify / remove an assignment (option 6, Screen 6) |
| Code v6 | `code-v6` | 12.12.2026 | Classroom request email draft with a suggested time (option 7, Screen 7), saving the timetable to `output/timetable.csv` (option 8), fixes from testing |

## Known Limitations

- Code v6: all menu options (1–8) work.
- Classroom request emails are only saved as text files; the program does not send email.
- The program works with whole-hour slots between 09:00 and 17:00, Monday to Friday.
- The scheduling algorithm does not guarantee an optimal timetable; some sessions may remain unscheduled and are listed with a reason.
- Soft constraints (e.g. instructor preferences) are applied when possible, not always.

## Documents

- SRS: `docs/requirements/`
- SDD: `docs/design/`
- Checkpoint reports: `docs/checkpoints/`
- Test results: `docs/testing/Test-Results.pdf`
