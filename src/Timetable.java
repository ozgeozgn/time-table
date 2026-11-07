import java.util.ArrayList;
import java.util.List;

/**
 * Stores all assignments and answers whether a year group, instructor or room is free.
 * Only assign() and remove() change the list and the grid, so the two stay in sync.
 */
public class Timetable {

    private List<Assignment> assignments;
    private Session[][][] yearGrid;   // [4 years][5 days][8 slots]

    public Timetable() {
        this.assignments = new ArrayList<>();
        this.yearGrid = new Session[4][5][8];
    }

    public void assign(Assignment a) {
        // TODO (code-v3): add to the list and fill the year grid
    }

    /** Removes the assignment of the session and returns it, or null if it was not assigned. */
    public Assignment remove(Session s) {
        // TODO (code-v5)
        return null;
    }

    /** HC-03 */
    public boolean isYearFree(Session s, TimeSlot slot) {
        // TODO (code-v3)
        return false;
    }

    /** HC-01 */
    public boolean isInstructorFree(Session s, TimeSlot slot) {
        // TODO (code-v3)
        return false;
    }

    /** HC-02 */
    public boolean isRoomFree(Room room, Session s, TimeSlot slot) {
        // TODO (code-v3)
        return false;
    }
}
