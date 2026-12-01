/**
 * Represents a day and a one-hour slot.
 * day: 0 = Monday ... 4 = Friday; slot: 0 = 09:00-10:00 ... 7 = 16:00-17:00.
 */
public class TimeSlot {

    private static final String[] DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    private int day;
    private int slot;

    public TimeSlot(int day, int slot) {
        this.day = day;
        this.slot = slot;
    }

    /** True if a block of the given hours starting here ends by 17:00 (HC-04). */
    public boolean fitsInDay(int hours) {
        return slot + hours <= 8;
    }

    /** Returns the block as text, e.g. "Mon 09:00-12:00" for slot 0 and 3 hours. */
    public String format(int hours) {
        return String.format("%s %02d:00-%02d:00", DAY_NAMES[day], 9 + slot, 9 + slot + hours);
    }

    public int getDay() {
        return day;
    }

    public int getSlot() {
        return slot;
    }
}
