/**
 * Stores one special scheduling request from constraints.txt and whether it is mandatory.
 */
public class SpecialRequest {

    private Course course;
    private SessionType sessionType;   // SENG301-L -> LAB; SENG301 or SENG301-T -> THEORY (SRS Q4)
    private RequestType type;
    private boolean mandatory;
    private TimeSlot slot;   // only for FIXED_TIME: first hour of the block
    private Room room;       // only for REQUIRED_ROOM

    public SpecialRequest(Course course, SessionType sessionType, RequestType type, boolean mandatory,
                          TimeSlot slot, Room room) {
        this.course = course;
        this.sessionType = sessionType;
        this.type = type;
        this.mandatory = mandatory;
        this.slot = slot;
        this.room = room;
    }

    /** True if this request belongs to the given session (SRS Q4). */
    public boolean appliesTo(Session s) {
        if (s.getCourse() != course) {
            return false;
        }
        // LAB_BEFORE_THEORY is about the whole course; the other types name one session
        return type == RequestType.LAB_BEFORE_THEORY || s.getType() == sessionType;
    }

    public Course getCourse() {
        return course;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    public RequestType getType() {
        return type;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public Room getRoom() {
        return room;
    }
}
