/**
 * Represents one block of a course (theory or laboratory) that must be placed.
 */
public class Session {

    private Course course;
    private SessionType type;
    private int hours;

    public Session(Course course, SessionType type, int hours) {
        this.course = course;
        this.type = type;
        this.hours = hours;
    }

    /** Returns the session name, e.g. SENG201-T or SENG201-L. */
    public String getId() {
        // TODO (code-v2)
        return null;
    }

    /** THEORY needs a CLASSROOM, LAB needs a LABORATORY (SRS Q3, HC-06). */
    public RoomType getRequiredRoomType() {
        // TODO (code-v3)
        return null;
    }
}
