import java.util.ArrayList;
import java.util.List;

/**
 * Stores one instructor and answers whether the instructor is available in, or prefers, a slot.
 */
public class Instructor {

    private String id;
    private String name;
    private List<Course> courses;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> preferredSlots;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.courses = new ArrayList<>();
        this.unavailableSlots = new ArrayList<>();
        this.preferredSlots = new ArrayList<>();
    }

    public void addCourse(Course c) {
        // TODO (code-v2)
    }

    /** True if no hour of the block is an unavailable slot (HC-07). */
    public boolean isAvailable(TimeSlot slot, int hours) {
        // TODO (code-v4)
        return false;
    }

    /** True if the slot is one of the preferred slots (SC-02). */
    public boolean prefers(TimeSlot slot) {
        // TODO (code-v5)
        return false;
    }
}
