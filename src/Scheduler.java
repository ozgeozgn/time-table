import java.util.ArrayList;
import java.util.List;

/**
 * Runs the automatic scheduling algorithm and records unscheduled sessions and warnings.
 */
public class Scheduler {

    private DataLoader data;
    private Timetable timetable;
    private ConstraintChecker checker;
    private List<UnscheduledSession> unscheduled;
    private List<String> warnings;

    public Scheduler(DataLoader data) {
        this.data = data;
        this.timetable = new Timetable();
        this.checker = new ConstraintChecker(timetable, data.getRequests());
        this.unscheduled = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    /** Places all sessions: fixed-time sessions first, then by course code (SDD 6.1). */
    public void generate() {
        // TODO (code-v3)
    }

    private void scheduleFixedRequests() {
        // TODO (code-v5): mandatory FIXED_TIME requests (HC-08)
    }

    /** Tries candidate slots and rooms in order; returns true if the session was placed. */
    private boolean scheduleSession(Session s) {
        // TODO (code-v3)
        return false;
    }

    /** Returns the first room (alphabetical) that passes all hard constraints, or null. */
    private Room findRoom(Session s, TimeSlot slot) {
        // TODO (code-v3)
        return null;
    }

    /** Suggests a time at which both the year group and the instructor are free (FR-29). */
    public TimeSlot suggestSlot(Session s) {
        // TODO (code-v6)
        return null;
    }

    /** Moves a session after the same hard-constraint checks; returns the violation messages (FR-23 – FR-27). */
    public List<String> modify(Session s, TimeSlot slot, Room r) {
        // TODO (code-v5)
        return new ArrayList<>();
    }
}
