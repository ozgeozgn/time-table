import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Prints timetables, session lists and the scheduling report, and saves the timetable to a file.
 */
public class ReportPrinter {

    /** Result of every session and the summary line (Screen 3). */
    public void printSummary(Scheduler s) {
        System.out.println("=== AUTOMATIC TIMETABLE GENERATION ===");
        System.out.println("Step 1/2: Processing fixed-time requests...");
        int scheduled = 0;
        boolean step2 = false;
        boolean anyFixed = false;
        for (Session session : s.getSessions()) {
            SpecialRequest fixed = s.getChecker().findRequest(session, RequestType.FIXED_TIME);
            boolean isFixed = fixed != null && fixed.isMandatory();
            anyFixed = anyFixed || isFixed;
            if (!isFixed && !step2) {
                step2 = true;
                if (!anyFixed) {
                    System.out.println("  (no mandatory fixed-time requests)");
                }
                System.out.println();
                System.out.println("Step 2/2: Scheduling remaining sessions (course code order, theory before lab)...");
            }
            Assignment placed = null;
            for (Assignment a : s.getTimetable().getAssignments()) {
                if (a.getSession() == session) {
                    placed = a;
                }
            }
            if (placed != null) {
                scheduled++;
                SpecialRequest room = s.getChecker().findRequest(session, RequestType.REQUIRED_ROOM);
                String note = "";
                if (isFixed) {
                    note = "   (fixed by request)";
                } else if (room != null && room.getRoom() == placed.getRoom()) {
                    note = room.isMandatory() ? "   (special request: must use " + room.getRoom().getId() + ")"
                            : "   (preferred room " + room.getRoom().getId() + ")";
                }
                System.out.printf("  [OK]   %-10s %-16s %-6s%s%n", session.getId(),
                        placed.getSlot().format(session.getHours()), placed.getRoom().getId(), note);
            } else {
                for (UnscheduledSession u : s.getUnscheduled()) {
                    if (u.getSession() == session) {
                        System.out.printf("  [FAIL] %-10s %s%n", session.getId(), u.getReason());
                    }
                }
            }
        }
        for (String w : s.getWarnings()) {
            System.out.println("  [WARN] " + w);
        }
        System.out.println();
        System.out.println("--------------------------------------------------");
        System.out.println("SUMMARY  Total sessions: " + s.getSessions().size() + " | Scheduled: " + scheduled
                + " | Unscheduled: " + s.getUnscheduled().size() + " | Warnings: " + s.getWarnings().size());
        System.out.println("--------------------------------------------------");
    }

    /** Weekly grid of one year group, its session details and its unscheduled sessions (Screen 4, FR-18, NFR-04). */
    public void printYearTimetable(Scheduler s, int year) {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        String[][] cells = new String[5][8];
        List<Assignment> ofYear = new ArrayList<>();
        for (Assignment a : s.getTimetable().getAssignments()) {
            Session session = a.getSession();
            if (session.getCourse().getYear() == year) {
                ofYear.add(a);
                for (int h = 0; h < session.getHours(); h++) {
                    cells[a.getSlot().getDay()][a.getSlot().getSlot() + h] = session.getId() + " " + a.getRoom().getId();
                }
            }
        }

        // 1 + 13 + 1 + 5 x (16 + 1) = 100 characters per line (NFR-04)
        String line = "+-------------+" + "----------------+".repeat(5);
        System.out.println("=== WEEKLY TIMETABLE - YEAR " + year + " ===");
        System.out.println(line);
        StringBuilder header = new StringBuilder("| Time        |");
        for (String d : days) {
            header.append(String.format(" %-14s |", d));
        }
        System.out.println(header);
        System.out.println(line);
        for (int slot = 0; slot < 8; slot++) {
            StringBuilder row = new StringBuilder(String.format("| %02d:00-%02d:00 |", 9 + slot, 10 + slot));
            for (int day = 0; day < 5; day++) {
                String c = (cells[day][slot] == null) ? "" : cells[day][slot];
                if (c.length() > 14) {
                    c = c.substring(0, c.indexOf(' '));   // session only; the room is in "Session details"
                }
                if (c.length() > 14) {
                    c = c.substring(0, 14);
                }
                row.append(String.format(" %-14s |", c));
            }
            System.out.println(row);
        }
        System.out.println(line);
        System.out.println("T = Theory, L = Laboratory");

        if (!ofYear.isEmpty()) {
            ofYear.sort(Comparator.comparing((Assignment a) -> a.getSession().getCourse().getCode())
                    .thenComparing(a -> a.getSession().getType()));
            System.out.println();
            System.out.println("Session details:");
            for (Assignment a : ofYear) {
                printSessionLine(a);
            }
        }

        StringBuilder missing = new StringBuilder();
        for (UnscheduledSession u : s.getUnscheduled()) {
            if (u.getSession().getCourse().getYear() == year) {
                missing.append(missing.length() == 0 ? "" : ", ")
                        .append(u.getSession().getId()).append(" (").append(u.getSession().getHours()).append(" h)");
            }
        }
        if (missing.length() > 0) {
            System.out.println();
            System.out.println("Not scheduled for Year " + year + ": " + missing + " -> see option 5");
        }
    }

    /** All scheduled sessions, ordered by year and session name (FR-19). */
    public void printAllSessions(Timetable t) {
        List<Assignment> all = new ArrayList<>(t.getAssignments());
        all.sort(Comparator.comparing((Assignment a) -> a.getSession().getCourse().getYear())
                .thenComparing(a -> a.getSession().getId()));
        System.out.println("=== ALL SCHEDULED SESSIONS ===");
        if (all.isEmpty()) {
            System.out.println("No session is scheduled.");
            return;
        }
        System.out.printf("  %-10s %-36s %-12s %-16s %s%n", "Session", "Title", "Instructor", "Time", "Room");
        for (Assignment a : all) {
            printSessionLine(a);
        }
        System.out.println("Total: " + all.size() + " scheduled sessions");
    }

    /** NO_ROOM and CONSTRAINT sessions, then soft-constraint warnings (Screen 5, FR-20 – FR-22). */
    public void printUnscheduled(Scheduler s) {
        System.out.println("=== UNSCHEDULED SESSIONS ===");
        List<UnscheduledSession> list = new ArrayList<>();
        for (ProblemType type : ProblemType.values()) {   // NO_ROOM first, then CONSTRAINT (FR-21)
            for (UnscheduledSession u : s.getUnscheduled()) {
                if (u.getProblemType() == type) {
                    list.add(u);
                }
            }
        }
        if (list.isEmpty()) {
            System.out.println("All sessions are scheduled.");
        } else {
            System.out.printf("%-3s %-10s %-5s %-6s %-9s %-13s %s%n",
                    "#", "Session", "Year", "Hours", "Students", "Problem type", "Reason");
            int noRoom = 0;
            for (int i = 0; i < list.size(); i++) {
                UnscheduledSession u = list.get(i);
                Session session = u.getSession();
                if (u.getProblemType() == ProblemType.NO_ROOM) {
                    noRoom++;
                }
                System.out.printf("%-3d %-10s %-5d %-6d %-9d %-13s %s%n", i + 1, session.getId(),
                        session.getCourse().getYear(), session.getHours(), session.getCourse().getStudents(),
                        u.getProblemType().name().replace('_', ' '), u.getReason());
            }
            System.out.println();
            if (noRoom > 0) {
                System.out.println("-> NO ROOM sessions can be solved with a classroom request (option 7).");
            }
            if (noRoom < list.size()) {
                System.out.println("-> CONSTRAINT sessions must be resolved by the coordinator "
                        + "(change the request or contact the instructor).");
            }
        }

        System.out.println();
        System.out.println("=== SOFT-CONSTRAINT WARNINGS ===");
        if (s.getWarnings().isEmpty()) {
            System.out.println("No warnings.");
        }
        for (String w : s.getWarnings()) {
            System.out.println("- " + w);
        }
    }

    /** One line with session, title, instructor, time and room. */
    private void printSessionLine(Assignment a) {
        Session session = a.getSession();
        String title = session.getCourse().getTitle();
        if (title.length() > 36) {
            title = title.substring(0, 36);
        }
        System.out.printf("  %-10s %-36s %-12s %-16s %s%n", session.getId(), title,
                session.getCourse().getInstructor().getName(), a.getSlot().format(session.getHours()),
                a.getRoom().getId());
    }

    /** Writes output/timetable.csv, one line per scheduled session (FR-33); returns false on a write error. */
    public boolean saveToFile(Timetable t, String path) {
        List<Assignment> all = new ArrayList<>(t.getAssignments());
        all.sort(Comparator.comparing((Assignment a) -> a.getSession().getCourse().getYear())
                .thenComparing(a -> a.getSlot().getDay())
                .thenComparing(a -> a.getSlot().getSlot()));
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            out.println("year,day,start,end,session,course,title,instructor,room");
            String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};
            for (Assignment a : all) {
                Session s = a.getSession();
                int start = 9 + a.getSlot().getSlot();
                out.println(s.getCourse().getYear() + "," + days[a.getSlot().getDay()] + ","
                        + String.format("%02d:00,%02d:00", start, start + s.getHours()) + ","
                        + s.getId() + "," + s.getCourse().getCode() + ","
                        + csv(s.getCourse().getTitle()) + "," + csv(s.getCourse().getInstructor().getName()) + ","
                        + a.getRoom().getId());
            }
            System.out.println("Saved " + all.size() + " sessions to " + path);
            return true;
        } catch (IOException e) {
            System.out.println("Could not write " + path + " (" + e.getMessage() + ")");
            return false;
        }
    }

    /** Puts a CSV value in quotes if it contains a comma or a quote. */
    private String csv(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
