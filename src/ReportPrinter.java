/**
 * Prints timetables, session lists and the scheduling report, and saves the timetable to a file.
 */
public class ReportPrinter {

    /** Result of every session and the summary line (Screen 3). */
    public void printSummary(Scheduler s) {
        System.out.println("=== AUTOMATIC TIMETABLE GENERATION ===");
        System.out.println("Scheduling sessions (course code order, theory before lab)...");
        int scheduled = 0;
        for (Session session : s.getSessions()) {
            Assignment placed = null;
            for (Assignment a : s.getTimetable().getAssignments()) {
                if (a.getSession() == session) {
                    placed = a;
                }
            }
            if (placed != null) {
                scheduled++;
                System.out.printf("  [OK]   %-10s %-16s %s%n", session.getId(),
                        placed.getSlot().format(session.getHours()), placed.getRoom().getId());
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

    /** Weekly grid of one year group (Screen 4). */
    public void printYearTimetable(Timetable t, int year) {
        // TODO (code-v4)
    }

    public void printAllSessions(Timetable t) {
        // TODO (code-v4)
    }

    /** NO_ROOM and CONSTRAINT sessions, then soft-constraint warnings (Screen 5). */
    public void printUnscheduled(Scheduler s) {
        // TODO (code-v4)
    }

    /** Writes output/timetable.csv (FR-33). */
    public void saveToFile(Timetable t, String path) {
        // TODO (code-v6)
    }
}
