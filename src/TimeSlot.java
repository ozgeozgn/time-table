/**
 * Represents a day and a one-hour slot.
 * day: 0 = Monday ... 4 = Friday; slot: 0 = 09:00-10:00 ... 7 = 16:00-17:00.
 */
public class TimeSlot {

    private int day;
    private int slot;

    public TimeSlot(int day, int slot) {
        this.day = day;
        this.slot = slot;
    }

    /** True if a block of the given hours starting here ends by 17:00 (HC-04). */
    public boolean fitsInDay(int hours) {
        // TODO (code-v3)
        return false;
    }
}
