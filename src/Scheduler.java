import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
        // A1: course codes in alphabetical order; a course's theory session before its lab session
        List<Course> courses = new ArrayList<>(data.getCourses());
        courses.sort(Comparator.comparing(Course::getCode));
        for (Course c : courses) {
            sessions.addAll(c.getSessions());
        }

        scheduleFixedRequests();   // code-v5
        for (Session s : sessions) {
            scheduleSession(s);
        }
    }

    private void scheduleFixedRequests() {
        // TODO (code-v5): mandatory FIXED_TIME requests (HC-08)
    }

    /** Tries candidate slots and rooms in order; returns true if the session was placed. */
    private boolean scheduleSession(Session s) {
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
        String typeName = s.getRequiredRoomType().name().toLowerCase();
        if (!anyType) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.NO_ROOM, "HC-06: no " + typeName + " in rooms.csv"));
            return false;
        }
        if (!anyRoom) {
            unscheduled.add(new UnscheduledSession(s, ProblemType.NO_ROOM,
                    "HC-05: no " + typeName + " with capacity >= " + s.getCourse().getStudents()));
            return false;
        }

        // A2: day by day, from the morning (Mon 09:00 ... Fri 16:00)
        for (int day = 0; day < 5; day++) {
            for (int slot = 0; slot < 8; slot++) {
                TimeSlot candidate = new TimeSlot(day, slot);
                Room room = findRoom(s, candidate);
                if (room != null) {
                    timetable.assign(new Assignment(s, candidate, room));
                    return true;
                }
            }
        }

        // A6: every slot and room violates a hard constraint -> CONSTRAINT
        unscheduled.add(new UnscheduledSession(s, ProblemType.CONSTRAINT,
                "no slot and room satisfy all hard constraints"));
        return false;
    }

    /** Returns the first room (alphabetical) that passes all hard constraints, or null. */
    private Room findRoom(Session s, TimeSlot slot) {
        // A3: rooms in alphabetical order; A4: all hard constraints for every slot-room pair
        List<Room> rooms = new ArrayList<>(data.getRooms().values());
        rooms.sort(Comparator.comparing(Room::getId));
        for (Room r : rooms) {
            if (checker.check(s, slot, r).isEmpty()) {
                return r;
            }
        }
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

    public Timetable getTimetable() {
        return timetable;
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
