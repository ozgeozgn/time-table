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
        return course.getCode() + (type == SessionType.THEORY ? "-T" : "-L");
    }

    public Course getCourse() {
        return course;
    }

    public SessionType getType() {
        return type;
    }

    public int getHours() {
        return hours;
    }

    /** THEORY needs a CLASSROOM, LAB needs a LABORATORY (SRS Q3, HC-06). */
    public RoomType getRequiredRoomType() {
        return (type == SessionType.THEORY) ? RoomType.CLASSROOM : RoomType.LABORATORY;
    }
}
