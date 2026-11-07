import java.util.ArrayList;
import java.util.List;

/**
 * Checks a proposed session-slot-room combination against the hard and soft constraints.
 */
public class ConstraintChecker {

    private Timetable timetable;
    private List<SpecialRequest> requests;

    public ConstraintChecker(Timetable timetable, List<SpecialRequest> requests) {
        this.timetable = timetable;
        this.requests = requests;
    }

    /** Runs HC-01 ... HC-09 and returns the violated codes with a message; empty if valid. */
    public List<String> check(Session s, TimeSlot slot, Room room) {
        // TODO (code-v3: HC-01 – HC-06, code-v4: HC-07, HC-09, code-v5: HC-08)
        return new ArrayList<>();
    }

    /** Runs SC-01 ... SC-04 and returns warnings. */
    public List<String> checkSoft(Session s, TimeSlot slot) {
        // TODO (code-v5)
        return new ArrayList<>();
    }
}
