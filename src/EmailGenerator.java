import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Generates and saves the classroom request email for a NO_ROOM session (Screen 7).
 */
public class EmailGenerator {

    private static final String[] DAY_NAMES = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    /** Builds the email draft to the Student Affairs Office (FR-30); slot may be null if no time is free. */
    public String createDraft(UnscheduledSession u, TimeSlot slot) {
        Session s = u.getSession();
        Course c = s.getCourse();
        String kind = (s.getType() == SessionType.THEORY) ? "Theory" : "Laboratory";
        String roomType = (s.getRequiredRoomType() == RoomType.CLASSROOM) ? "Classroom" : "Laboratory";
        String time;
        if (slot == null) {
            time = "any time (no common free time was found)";
        } else {
            time = String.format("%s, %02d:00-%02d:00", DAY_NAMES[slot.getDay()],
                    9 + slot.getSlot(), 9 + slot.getSlot() + s.getHours());
        }
        String nl = System.lineSeparator();
        return "Subject: Classroom Request - " + c.getCode() + nl
                + nl
                + "Dear Student Affairs Office," + nl
                + nl
                + "We are preparing the department course timetable for the upcoming semester." + nl
                + "A suitable classroom could not be assigned for the following session:" + nl
                + nl
                + "Course: " + c.getCode() + " - " + c.getTitle() + " (" + kind + ")" + nl
                + "Number of Students: " + c.getStudents() + nl
                + "Required Room Type: " + roomType + nl
                + "Duration: " + s.getHours() + " hours" + nl
                + "Preferred Time: " + time + nl
                + nl
                + "We kindly request your assistance in identifying an available room" + nl
                + "that meets these requirements." + nl
                + nl
                + "Best regards," + nl
                + "Department Timetable Coordinator" + nl;
    }

    /** Saves the draft to output/classroom_request_<COURSE>.txt (FR-41); returns false if it cannot be written. */
    public boolean saveDraft(String draft, String path) {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            out.print(draft);
            return true;
        } catch (IOException e) {
            System.out.println("Could not write " + path + " (" + e.getMessage() + ")");
            return false;
        }
    }
}
