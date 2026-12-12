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

    /** Adds the assignment to the list and marks every hour of the block in the year grid. */
    public void assign(Assignment a) {
        assignments.add(a);
        Session s = a.getSession();
        int year = s.getCourse().getYear() - 1;
        for (int h = 0; h < s.getHours(); h++) {
            yearGrid[year][a.getSlot().getDay()][a.getSlot().getSlot() + h] = s;
        }
    }

    /** Removes the assignment of the session and returns it, or null if it was not assigned. */
    public Assignment remove(Session s) {
        for (Assignment a : assignments) {
            if (a.getSession() == s) {
                assignments.remove(a);
                int year = s.getCourse().getYear() - 1;
                for (int h = 0; h < s.getHours(); h++) {
                    yearGrid[year][a.getSlot().getDay()][a.getSlot().getSlot() + h] = null;
                }
                return a;
            }
        }
        return null;
    }

    /** HC-03: true if no hour of the block is already used by the session's year group. */
    public boolean isYearFree(Session s, TimeSlot slot) {
        if (!slot.fitsInDay(s.getHours())) {   // the grid has no slots after 17:00
            return false;
        }
        int year = s.getCourse().getYear() - 1;
        for (int h = 0; h < s.getHours(); h++) {
            if (yearGrid[year][slot.getDay()][slot.getSlot() + h] != null) {
                return false;
            }
        }
        return true;
    }

    /** HC-01: true if the session's instructor teaches nothing else during the block. */
    public boolean isInstructorFree(Session s, TimeSlot slot) {
        Instructor instructor = s.getCourse().getInstructor();
        for (Assignment a : assignments) {
            if (a.getSession().getCourse().getInstructor() == instructor && a.overlaps(slot, s.getHours())) {
                return false;
            }
        }
        return true;
    }

    /** HC-02: true if nothing else is in the room during the block. */
    public boolean isRoomFree(Room room, Session s, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getRoom() == room && a.overlaps(slot, s.getHours())) {
                return false;
            }
        }
        return true;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public Session[][][] getYearGrid() {
        return yearGrid;
    }
}
