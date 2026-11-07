/**
 * Stores one special scheduling request from constraints.txt and whether it is mandatory.
 */
public class SpecialRequest {

    private Course course;
    private RequestType type;
    private boolean mandatory;
    private TimeSlot slot;   // only for FIXED_TIME
    private Room room;       // only for REQUIRED_ROOM

    public SpecialRequest(Course course, RequestType type, boolean mandatory, TimeSlot slot, Room room) {
        this.course = course;
        this.type = type;
        this.mandatory = mandatory;
        this.slot = slot;
        this.room = room;
    }

    /** True if this request belongs to the given session (SRS Q4). */
    public boolean appliesTo(Session s) {
        // TODO (code-v5)
        return false;
    }
}
