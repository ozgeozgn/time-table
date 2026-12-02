# Team Agreement — Team 06

| Project | Department Course Timetable Management System |
|---|---|
| Team | 06 |
| Members | Elif Göndür (@elifgondur), Özge Özgen (@ozgeozgn) |
| Repository | https://github.com/ozgeozgn/time-table |
| Date | 02.12.2026 |

This agreement covers the points of the Term Project Guide, §7.1.

## 1. Communication

- We are friends and talk every day, in person and by phone messages.
- Expected response time: the same day. If a question blocks the work, we call instead of writing.
- Decisions about requirements or design are written down where they belong (SRS, SDD or a release note), not only in messages.

## 2. Weekly meeting

- We meet every weekend (Saturday or Sunday) and usually work together for the whole day on one computer.
- Each weekend starts with a short meeting (about 30 minutes, Guide §7.2):
  1. Each member shows what they finished and runs it.
  2. Problems: what blocks us and how we will solve it.
  3. Next week: tasks, who does each one, and the deliverable that is due.
  4. Three lines of notes (done / next / problem), used later for the Contributions tables.
- If the weekend is not possible, we choose another day in the same week.

## 3. Who edits which document

- Documents rotate weekly. At the weekly meeting we decide who edits which document (SRS, SDD, README, release note, checkpoint report, test results) that week; the other member reviews it.
- Each member writes both code and documentation (Guide §7.3).
- The class diagram and the scheduling flowchart are drawn together in the same session.

## 4. Reviewing code before a version tag

Before every tag (`code-v1` … `code-v6`, `final`):

1. Both members pull the latest `main`, compile with `javac -encoding UTF-8 -d out src/*.java` and run the program.
2. Each member runs the menu options of the version with the sample data and explains the other member's changes.
3. We check that the class diagram matches the Java code of the version.
4. We check that both members have commits in the version.
5. Only then is the tag created and the release note (Code Version Notes) published.

## 5. If a member cannot work for a week

- The member tells the partner as early as possible.
- We move that week's tasks between us or to the next week.
- If a deliverable or a checkpoint is affected, we tell the instructor before the deadline.

## 6. AI tools

- AI tools are used only according to the instructor's guidelines (Guide §7.4) and are declared in the AI-Use table of each document.
- We check everything they produce and do not submit code or text that we cannot both explain.
