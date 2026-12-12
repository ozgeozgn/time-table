import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Checks a proposed session-slot-room combination against the hard and soft constraints.
 */
public class ConstraintChecker {

    private static final String[] DAY_NAMES = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private static final int MIN_GAP = 2;   // SC-03: a free period of 2 hours or more is an unnecessary gap

    private Timetable timetable;
    private List<SpecialRequest> requests;

    public ConstraintChecker(Timetable timetable, List<SpecialRequest> requests) {
        this.timetable = timetable;
        this.requests = requests;
    }

    /** Runs HC-01 ... HC-09 and returns the violated codes with a message; empty if valid. */
    public List<String> check(Session s, TimeSlot slot, Room room) {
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
            violations.add("HC-06: " + room.getId() + " is a " + room.getType().name().toLowerCase(Locale.ROOT)
                    + ", " + s.getId() + " needs a " + s.getRequiredRoomType().name().toLowerCase(Locale.ROOT));
        }

        // Mandatory requests are hard constraints (FR-34)
        SpecialRequest fixed = findRequest(s, RequestType.FIXED_TIME);
        if (fixed != null && fixed.isMandatory()
                && (fixed.getSlot().getDay() != slot.getDay() || fixed.getSlot().getSlot() != slot.getSlot())) {
            violations.add("HC-08: " + s.getId() + " must be at " + fixed.getSlot().format(s.getHours()));
        }
        SpecialRequest required = findRequest(s, RequestType.REQUIRED_ROOM);
        if (required != null && required.isMandatory() && required.getRoom() != room) {
            violations.add("FR-34: " + s.getId() + " must use " + required.getRoom().getId() + " (mandatory request)");
        }
        return violations;
    }

    /** Runs SC-01 ... SC-04 for a placed session and returns warnings. */
    public List<String> checkSoft(Session s, TimeSlot slot) {
        List<String> warnings = new ArrayList<>();
        Course course = s.getCourse();

        // SC-01: the lab block should start after the theory block ends, unless a request allows it
        if (findRequest(s, RequestType.LAB_BEFORE_THEORY) == null) {
            TimeSlot theory = null;
            TimeSlot lab = null;
            int theoryHours = course.getTheoryHours();
            for (Assignment a : timetable.getAssignments()) {
                if (a.getSession().getCourse() == course) {
                    if (a.getSession().getType() == SessionType.THEORY) {
                        theory = a.getSlot();
                    } else {
                        lab = a.getSlot();
                    }
                }
            }
            if (theory != null && lab != null) {
                int theoryEnd = theory.getDay() * 8 + theory.getSlot() + theoryHours;
                int labStart = lab.getDay() * 8 + lab.getSlot();
                if (labStart < theoryEnd) {
                    warnings.add("SC-01: " + course.getCode() + " lab is placed before its theory");
                }
            }
        }

        // SC-02: every hour of the block should be inside the instructor's preferred times
        Instructor instructor = course.getInstructor();
        if (!instructor.getPreferredSlots().isEmpty()) {
            boolean allPreferred = true;
            for (int h = 0; h < s.getHours(); h++) {
                if (!instructor.prefers(new TimeSlot(slot.getDay(), slot.getSlot() + h))) {
                    allPreferred = false;
                }
            }
            if (!allPreferred) {
                String times = (instructor.getPreferredSlots().get(0).getSlot() < 3) ? "morning" : "afternoon";
                warnings.add("SC-02: " + s.getId() + " placed at " + slot.format(s.getHours()) + "; "
                        + instructor.getName() + " prefers " + times + " hours");
            }
        }

        // Preferred fixed time that could not be met (FR-34: preferred requests are soft)
        SpecialRequest fixed = findRequest(s, RequestType.FIXED_TIME);
        if (fixed != null && !fixed.isMandatory()
                && (fixed.getSlot().getDay() != slot.getDay() || fixed.getSlot().getSlot() != slot.getSlot())) {
            warnings.add("FR-34: " + s.getId() + " preferred time " + fixed.getSlot().format(s.getHours())
                    + " not met; placed at " + slot.format(s.getHours()));
        }

        // SC-03: warn if this session makes the longest free period inside its year group's day longer
        Session[] day = timetable.getYearGrid()[course.getYear() - 1][slot.getDay()];
        int[] with = longestGap(day, null);
        int[] without = longestGap(day, s);
        if (with[0] >= MIN_GAP && with[0] > without[0]) {
            warnings.add(String.format("SC-03: Year %d will have a %d-hour gap on %s (%02d:00-%02d:00), next to %s",
                    course.getYear(), with[0], DAY_NAMES[slot.getDay()], 9 + with[1], 9 + with[1] + with[0], s.getId()));
        }

        // SC-04 is always satisfied: every block is placed in consecutive slots
        return warnings;
    }

    /** Returns the request of the given type that applies to the session, or null. */
    public SpecialRequest findRequest(Session s, RequestType type) {
        for (SpecialRequest r : requests) {
            if (r.getType() == type && r.appliesTo(s)) {
                return r;
            }
        }
        return null;
    }

    /** Longest run of empty slots between two used slots of one day: {length, first slot}; ignore is treated as empty. */
    private int[] longestGap(Session[] day, Session ignore) {
        int best = 0;
        int bestStart = 0;
        int lastUsed = -1;
        for (int i = 0; i < day.length; i++) {
            if (day[i] != null && day[i] != ignore) {
                if (lastUsed >= 0 && i - lastUsed - 1 > best) {
                    best = i - lastUsed - 1;
                    bestStart = lastUsed + 1;
                }
                lastUsed = i;
            }
        }
        return new int[] {best, bestStart};
    }
}
