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
        // TODO (code-v5: HC-08)
        List<String> violations = new ArrayList<>();
        String time = slot.format(s.getHours());

        // HC-04 first: the other time checks need a block that ends by 17:00
        if (!slot.fitsInDay(s.getHours())) {
            violations.add("HC-04: " + s.getId() + " would end after 17:00");
        } else {
            if (!timetable.isInstructorFree(s, slot)) {
                violations.add("HC-01: instructor " + s.getCourse().getInstructor().getName()
                        + " already teaches at " + time);
            }
            if (!timetable.isRoomFree(room, s, slot)) {
                violations.add("HC-02: " + room.getId() + " is already used at " + time);
            }
            if (!timetable.isYearFree(s, slot)) {
                violations.add("HC-03: Year " + s.getCourse().getYear() + " already has a session at " + time);
            }
            if (!s.getCourse().getInstructor().isAvailable(slot, s.getHours())) {
                violations.add("HC-07: instructor " + s.getCourse().getInstructor().getName()
                        + " is unavailable at " + time);
            }
            if (!room.isAvailable(slot, s.getHours())) {
                violations.add("HC-09: " + room.getId() + " is unavailable at " + time);
            }
        }
        if (room.getCapacity() < s.getCourse().getStudents()) {
            violations.add("HC-05: " + room.getId() + " has " + room.getCapacity() + " seats, "
                    + s.getId() + " needs " + s.getCourse().getStudents());
        }
        if (room.getType() != s.getRequiredRoomType()) {
            violations.add("HC-06: " + room.getId() + " is a " + room.getType().name().toLowerCase()
                    + ", " + s.getId() + " needs a " + s.getRequiredRoomType().name().toLowerCase());
        }
        return violations;
    }

    /** Runs SC-01 ... SC-04 and returns warnings. */
    public List<String> checkSoft(Session s, TimeSlot slot) {
        // TODO (code-v5)
        return new ArrayList<>();
    }
}
