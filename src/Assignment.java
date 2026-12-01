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
        if (this.slot.getDay() != slot.getDay()) {
            return false;
        }
        int start = this.slot.getSlot();
        int end = start + session.getHours();              // first free slot after this assignment
        int otherStart = slot.getSlot();
        int otherEnd = otherStart + hours;
        return start < otherEnd && otherStart < end;
    }

    public Session getSession() {
        return session;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public Room getRoom() {
        return room;
    }
}
