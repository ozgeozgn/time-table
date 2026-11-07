/**
 * Records that one session is placed in one time slot and one room.
 */
public class Assignment {

    private Session session;
    private TimeSlot slot;
    private Room room;

    public Assignment(Session session, TimeSlot slot, Room room) {
        this.session = session;
        this.slot = slot;
        this.room = room;
    }

    /** True if this assignment overlaps a block of the given hours starting at the slot. */
    public boolean overlaps(TimeSlot slot, int hours) {
        // TODO (code-v3)
        return false;
    }
}
