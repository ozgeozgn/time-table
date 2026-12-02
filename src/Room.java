import java.util.List;

/**
 * Stores one classroom or laboratory and answers whether it can host a given session.
 */
public class Room {

    private String id;
    private RoomType type;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room(String id, RoomType type, int capacity, List<TimeSlot> unavailableSlots) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = unavailableSlots;
    }

    public String getId() {
        return id;
    }

    public RoomType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    /** True if the room type matches and the capacity is large enough (HC-05, HC-06). */
    public boolean isSuitableFor(Session s) {
        return type == s.getRequiredRoomType() && capacity >= s.getCourse().getStudents();
    }

    /** True if no hour of the block is an unavailable slot of the room (HC-09). */
    public boolean isAvailable(TimeSlot slot, int hours) {
        for (TimeSlot u : unavailableSlots) {
            if (u.getDay() == slot.getDay() && u.getSlot() >= slot.getSlot() && u.getSlot() < slot.getSlot() + hours) {
                return false;
            }
        }
        return true;
    }
}
