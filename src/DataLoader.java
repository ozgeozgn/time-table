import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and validates the four input files and keeps the loaded objects and warnings.
 */
public class DataLoader {

    private List<Course> courses;
    private Map<String, Instructor> instructors;
    private Map<String, Room> rooms;
    private List<SpecialRequest> requests;
    private List<String> warnings;

    public DataLoader() {
        this.courses = new ArrayList<>();
        this.instructors = new HashMap<>();
        this.rooms = new HashMap<>();
        this.requests = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    /** Reads all input files from the given folder, instructors first (FR-01 – FR-07). */
    public void loadAll(String folder) {
        // TODO (code-v2): readInstructors, readCourses, readRooms, readRequests
    }

    private void readInstructors(String path) {
        // TODO (code-v2): read instructors.txt (FR-02)
    }

    private void readCourses(String path) {
        // TODO (code-v2): read courses.csv (FR-01)
    }

    private void readRooms(String path) {
        // TODO (code-v2): read rooms.csv (FR-03)
    }

    private void readRequests(String path) {
        // TODO (code-v2): read constraints.txt (FR-04)
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }
}
