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

    public Instructor(String id, String name, List<TimeSlot> unavailableSlots, List<TimeSlot> preferredSlots) {
        this.id = id;
        this.name = name;
        this.courses = new ArrayList<>();
        this.unavailableSlots = unavailableSlots;
        this.preferredSlots = preferredSlots;
    }

    /** Assigned courses are taken from courses.csv (SRS FR-02). */
    public void addCourse(Course c) {
        courses.add(c);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Course> getCourses() {
        return courses;
    }

    /** True if no hour of the block is an unavailable slot (HC-07). */
    public boolean isAvailable(TimeSlot slot, int hours) {
        for (TimeSlot u : unavailableSlots) {
            if (u.getDay() == slot.getDay() && u.getSlot() >= slot.getSlot() && u.getSlot() < slot.getSlot() + hours) {
                return false;
            }
        }
        return true;
    }

    /** True if the slot is one of the preferred slots (SC-02). */
    public boolean prefers(TimeSlot slot) {
        for (TimeSlot p : preferredSlots) {
            if (p.getDay() == slot.getDay() && p.getSlot() == slot.getSlot()) {
                return true;
            }
        }
        return false;
    }

    public List<TimeSlot> getPreferredSlots() {
        return preferredSlots;
    }
}
