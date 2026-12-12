import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Runs the automatic scheduling algorithm and records unscheduled sessions and warnings.
 */
public class Scheduler {

    private DataLoader data;
    private Timetable timetable;
    private ConstraintChecker checker;
    private List<Session> sessions;   // all sessions in the order they are scheduled
    private List<UnscheduledSession> unscheduled;
    private List<String> warnings;

    public Scheduler(DataLoader data) {
        this.data = data;
        this.timetable = new Timetable();
        this.checker = new ConstraintChecker(timetable, data.getRequests());
        this.sessions = new ArrayList<>();
        this.unscheduled = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    /** Places all sessions: fixed-time sessions first, then by course code (SDD 6.1). */
    public void generate() {
        scheduleFixedRequests();

        // A1: course codes in alphabetical order; a course's theory session before its lab session
        List<Course> courses = new ArrayList<>(data.getCourses());
        courses.sort(Comparator.comparing(Course::getCode));
        for (Course c : courses) {
            for (Session s : c.getSessions()) {
                if (!sessions.contains(s)) {   // fixed-time sessions are already done
                    sessions.add(s);
                    scheduleSession(s);
                }
            }
        }
        rebuildWarnings();
    }

    /** Step 1: sessions with a mandatory FIXED_TIME request, in course code order (FR-09, HC-08). */
    private void scheduleFixedRequests() {
        List<Course> courses = new ArrayList<>(data.getCourses());
        courses.sort(Comparator.comparing(Course::getCode));
        for (Course c : courses) {
            for (Session s : c.getSessions()) {
                SpecialRequest fixed = checker.findRequest(s, RequestType.FIXED_TIME);
                if (fixed != null && fixed.isMandatory()) {
                    sessions.add(s);
                    scheduleSession(s);
                }
            }
        }
    }

    /** Tries candidate slots and rooms in order; returns true if the session was placed. */
    private boolean scheduleSession(Session s) {
        String typeName = s.getRequiredRoomType().name().toLowerCase(Locale.ROOT);
        SpecialRequest required = checker.findRequest(s, RequestType.REQUIRED_ROOM);
        SpecialRequest fixed = checker.findRequest(s, RequestType.FIXED_TIME);

        // A5: if no room of the right type is big enough, no slot can help -> NO_ROOM
        boolean anyType = false;
        boolean anyRoom = false;
        for (Room r : data.getRooms().values()) {
            if (r.getType() == s.getRequiredRoomType()) {
                anyType = true;
            }
            if (r.isSuitableFor(s)) {
                anyRoom = true;
            }
        }
        if (!anyType) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.NO_ROOM, "HC-06: no " + typeName + " in rooms.csv"));
            return false;
        }
        if (!anyRoom) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.NO_ROOM,
                    "HC-05: no " + typeName + " with capacity >= " + s.getCourse().getStudents()));
            return false;
        }
        // A mandatory room that does not suit the session can never be used (FR-35)
        if (required != null && required.isMandatory() && !required.getRoom().isSuitableFor(s)) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.CONSTRAINT, "Required room "
                    + required.getRoom().getId() + " (FR-34) has the wrong type or too few seats (HC-05/HC-06)"));
            return false;
        }

        // A2 + FR-14: candidate slots
        List<TimeSlot> candidates = new ArrayList<>();
        if (fixed != null && fixed.isMandatory()) {
            candidates.add(fixed.getSlot());   // only the requested slot
        } else {
            List<TimeSlot> preferred = new ArrayList<>();
            List<TimeSlot> others = new ArrayList<>();
            Instructor instructor = s.getCourse().getInstructor();
            for (int day = 0; day < 5; day++) {
                for (int slot = 0; slot < 8; slot++) {
                    boolean allPreferred = !instructor.getPreferredSlots().isEmpty();
                    for (int h = 0; h < s.getHours(); h++) {
                        if (!instructor.prefers(new TimeSlot(day, slot + h))) {
                            allPreferred = false;
                        }
                    }
                    if (allPreferred) {
                        preferred.add(new TimeSlot(day, slot));
                    } else {
                        others.add(new TimeSlot(day, slot));
                    }
                }
            }
            if (fixed != null) {
                candidates.add(fixed.getSlot());   // a preferred fixed time is tried first
            }
            candidates.addAll(preferred);
            candidates.addAll(others);

            // SC-01: for a lab, try the slots after its theory block first (unless a request allows lab first)
            if (s.getType() == SessionType.LAB && checker.findRequest(s, RequestType.LAB_BEFORE_THEORY) == null) {
                for (Assignment a : timetable.getAssignments()) {
                    if (a.getSession().getCourse() == s.getCourse() && a.getSession().getType() == SessionType.THEORY) {
                        int theoryEnd = a.getSlot().getDay() * 8 + a.getSlot().getSlot() + a.getSession().getHours();
                        List<TimeSlot> after = new ArrayList<>();
                        List<TimeSlot> before = new ArrayList<>();
                        for (TimeSlot t : candidates) {
                            if (t.getDay() * 8 + t.getSlot() >= theoryEnd) {
                                after.add(t);
                            } else {
                                before.add(t);
                            }
                        }
                        candidates = after;
                        candidates.addAll(before);
                    }
                }
            }
        }

        for (TimeSlot candidate : candidates) {
            Room room = findRoom(s, candidate);
            if (room != null) {
                timetable.assign(new Assignment(s, candidate, room));
                return true;
            }
        }

        // A6: nothing fits -> CONSTRAINT
        if (fixed != null && fixed.isMandatory()) {
            // FR-35: show the fixed time and the hard constraint(s) it conflicts with
            List<String> best = null;
            for (Room r : sortedRooms(s)) {
                if (r.isSuitableFor(s)) {
                    List<String> v = checker.check(s, fixed.getSlot(), r);
                    if (best == null || v.size() < best.size()) {
                        best = v;
                    }
                }
            }
            unscheduled.add(new UnscheduledSession(s, ProblemType.CONSTRAINT, "Fixed time "
                    + fixed.getSlot().format(s.getHours()) + " (HC-08) violates " + String.join("; ", best)));
        } else {
            unscheduled.add(new UnscheduledSession(s, ProblemType.CONSTRAINT,
                    "no slot and room satisfy all hard constraints"));
        }
        return false;
    }

    /** Returns the first room (alphabetical) that passes all hard constraints, or null. */
    private Room findRoom(Session s, TimeSlot slot) {
        // A3: rooms in alphabetical order; A4: all hard constraints for every slot-room pair
        for (Room r : sortedRooms(s)) {
            if (checker.check(s, slot, r).isEmpty()) {
                return r;
            }
        }
        return null;
    }

    /** Rooms to try: a requested room first (only that one if mandatory), then alphabetical. */
    private List<Room> sortedRooms(Session s) {
        List<Room> rooms = new ArrayList<>(data.getRooms().values());
        rooms.sort(Comparator.comparing(Room::getId));
        SpecialRequest required = checker.findRequest(s, RequestType.REQUIRED_ROOM);
        if (required != null) {
            rooms.remove(required.getRoom());
            if (required.isMandatory()) {
                rooms.clear();
            }
            rooms.add(0, required.getRoom());
        }
        return rooms;
    }

    /** Suggests a time at which both the year group and the instructor are free (FR-29). */
    public TimeSlot suggestSlot(Session s) {
        SpecialRequest fixed = checker.findRequest(s, RequestType.FIXED_TIME);
        if (fixed != null && fixed.isMandatory()) {
            return fixed.getSlot();   // the requested time is the only possible one (HC-08)
        }
        // For a lab, prefer a time after its theory block (SC-01)
        int theoryEnd = 0;
        if (s.getType() == SessionType.LAB) {
            for (Assignment a : timetable.getAssignments()) {
                if (a.getSession().getCourse() == s.getCourse() && a.getSession().getType() == SessionType.THEORY) {
                    theoryEnd = a.getSlot().getDay() * 8 + a.getSlot().getSlot() + a.getSession().getHours();
                }
            }
        }
        Instructor instructor = s.getCourse().getInstructor();
        TimeSlot first = null;
        for (int day = 0; day < 5; day++) {
            for (int slot = 0; slot < 8; slot++) {
                TimeSlot t = new TimeSlot(day, slot);
                if (t.fitsInDay(s.getHours()) && timetable.isYearFree(s, t)
                        && timetable.isInstructorFree(s, t) && instructor.isAvailable(t, s.getHours())) {
                    if (day * 8 + slot >= theoryEnd) {
                        return t;   // first free time (after the theory block for a lab)
                    }
                    if (first == null) {
                        first = t;
                    }
                }
            }
        }
        return first;   // only times before the theory block are free
    }

    /**
     * Moves a session after the same hard-constraint checks (FR-23, FR-25, FR-26).
     * Returns the violation messages; if there is any, the current assignment is kept.
     */
    public List<String> modify(Session s, TimeSlot slot, Room r) {
        Assignment old = timetable.remove(s);
        List<String> violations = checker.check(s, slot, r);
        if (violations.isEmpty()) {
            timetable.assign(new Assignment(s, slot, r));
            unscheduled.removeIf(u -> u.getSession() == s);
        } else if (old != null) {
            timetable.assign(old);   // FR-26: keep the current assignment
        }
        rebuildWarnings();
        return violations;
    }

    /** Removes the assignment of a session; the session becomes unscheduled (FR-24). */
    public void remove(Session s) {
        if (timetable.remove(s) != null) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.CONSTRAINT, "removed by the coordinator"));
            rebuildWarnings();
        }
    }

    /** Recomputes the soft-constraint warnings of the current timetable (FR-22, FR-42). */
    private void rebuildWarnings() {
        warnings.clear();
        List<String> gaps = new ArrayList<>();
        for (Assignment a : timetable.getAssignments()) {
            for (String w : checker.checkSoft(a.getSession(), a.getSlot())) {
                // a gap has two neighbours; report it only once (the text before ", next to")
                String gap = w.startsWith("SC-03") ? w.substring(0, w.indexOf(", next to")) : null;
                if (gap != null && gaps.contains(gap)) {
                    continue;
                }
                if (gap != null) {
                    gaps.add(gap);
                }
                if (!warnings.contains(w)) {
                    warnings.add(w);
                }
            }
        }
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public ConstraintChecker getChecker() {
        return checker;
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public List<UnscheduledSession> getUnscheduled() {
        return unscheduled;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
