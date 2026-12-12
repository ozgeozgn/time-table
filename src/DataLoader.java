import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads and validates the four input files and keeps the loaded objects and warnings.
 */
public class DataLoader {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};
    private static final int FIRST_HOUR = 9;    // slot 0 starts at 09:00
    private static final int LAST_HOUR = 17;    // the last slot ends at 17:00

    private List<Course> courses;
    private Map<String, Instructor> instructors;
    private Map<String, Room> rooms;
    private List<SpecialRequest> requests;
    private List<String> warnings;

    public DataLoader() {
        this.courses = new ArrayList<>();
        this.instructors = new LinkedHashMap<>();
        this.rooms = new LinkedHashMap<>();
        this.requests = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    /** Reads all input files from the given folder, instructors first (FR-01 – FR-07). */
    public void loadAll(String folder) {
        courses.clear();
        instructors.clear();
        rooms.clear();
        requests.clear();
        warnings.clear();

        // FR-06: if a file is missing, load nothing and report the file name
        String[] names = {"instructors.txt", "courses.csv", "rooms.csv", "constraints.txt"};
        boolean missing = false;
        for (String name : names) {
            if (!new File(folder, name).isFile()) {
                warnings.add(name + ": file not found in " + folder + "/ -> no data loaded");
                missing = true;
            }
        }
        if (missing) {
            return;
        }

        // Order matters: courses refer to instructors, requests refer to courses and rooms.
        readInstructors(folder + "/instructors.txt");
        readCourses(folder + "/courses.csv");
        readRooms(folder + "/rooms.csv");
        readRequests(folder + "/constraints.txt");
    }

    /** Format: id; name; unavailable slots; preferred times (FR-02). */
    private void readInstructors(String path) {
        String file = "instructors.txt";
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split(";", -1);
            if (f.length != 4) {   // FR-37; more fields: a ";" inside a value
                warnings.add(file + ", line " + lineNo + ": " + f.length + " fields, 4 expected -> record skipped");
                continue;
            }
            String id = f[0].trim();
            String name = f[1].trim();
            if (id.isEmpty() || name.isEmpty()) {
                warnings.add(file + ", line " + lineNo + ": empty id or name -> record skipped");
                continue;
            }
            if (instructors.containsKey(id)) {
                warnings.add(file + ", line " + lineNo + ": duplicate instructor id \"" + id + "\" -> record skipped");
                continue;
            }
            List<TimeSlot> unavailable = parseSlots(f[2]);
            if (unavailable == null) {
                warnings.add(file + ", line " + lineNo + ": invalid unavailable slots \"" + f[2].trim() + "\" -> record skipped");
                continue;
            }
            // Morning = 09:00-12:00, Afternoon = 13:00-17:00, on every day
            String pref = f[3].trim();
            List<TimeSlot> preferred;
            if (pref.isEmpty()) {
                preferred = new ArrayList<>();
            } else if (pref.equalsIgnoreCase("Morning")) {
                preferred = parseSlots("Mon 09-12|Tue 09-12|Wed 09-12|Thu 09-12|Fri 09-12");
            } else if (pref.equalsIgnoreCase("Afternoon")) {
                preferred = parseSlots("Mon 13-17|Tue 13-17|Wed 13-17|Thu 13-17|Fri 13-17");
            } else {
                warnings.add(file + ", line " + lineNo + ": invalid preferred time \"" + pref + "\" -> record skipped");
                continue;
            }
            instructors.put(id, new Instructor(id, name, unavailable, preferred));
        }
    }

    /** Format: code, title, year, instructorId, theoryHours, labHours, students, roomType (FR-01). */
    private void readCourses(String path) {
        String file = "courses.csv";
        List<String> lines = readLines(path);
        for (int i = 1; i < lines.size(); i++) {   // line 1 (index 0) is the header
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split(",", -1);
            if (f.length != 8) {   // FR-37; more fields: a "," inside a value
                warnings.add(file + ", line " + lineNo + ": " + f.length + " fields, 8 expected (no commas inside values) -> record skipped");
                continue;
            }
            String code = f[0].trim();
            String title = f[1].trim();
            if (code.isEmpty() || findCourse(code) != null) {
                warnings.add(file + ", line " + lineNo + ": empty or duplicate course code \"" + code + "\" -> record skipped");
                continue;
            }
            // FR-36: invalid numbers skip the record
            int year = parseNumber(f[2], 1, 4);
            int theory = parseNumber(f[4], 0, 8);
            int lab = parseNumber(f[5], 0, 8);
            int students = parseNumber(f[6], 1, Integer.MAX_VALUE);
            if (year < 0) {
                warnings.add(file + ", line " + lineNo + ": invalid value \"" + f[2].trim() + "\" for year -> record skipped");
                continue;
            }
            if (theory < 0) {
                warnings.add(file + ", line " + lineNo + ": invalid value \"" + f[4].trim() + "\" for theory hours -> record skipped");
                continue;
            }
            if (lab < 0) {
                warnings.add(file + ", line " + lineNo + ": invalid value \"" + f[5].trim() + "\" for lab hours -> record skipped");
                continue;
            }
            if (theory == 0 && lab == 0) {
                warnings.add(file + ", line " + lineNo + ": theory and lab hours are both 0 -> record skipped");
                continue;
            }
            if (students < 0) {
                warnings.add(file + ", line " + lineNo + ": invalid value \"" + f[6].trim() + "\" for students -> record skipped");
                continue;
            }
            // SRS Q3: roomType is validated, but the session type decides the room type
            String roomType = f[7].trim();
            if (!roomType.equalsIgnoreCase("Classroom") && !roomType.equalsIgnoreCase("Laboratory")) {
                warnings.add(file + ", line " + lineNo + ": invalid room type \"" + roomType + "\" -> record skipped");
                continue;
            }
            String instructorId = f[3].trim();
            Instructor instructor = instructors.get(instructorId);
            if (instructor == null) {   // FR-38
                warnings.add(file + ", line " + lineNo + ": instructor \"" + instructorId + "\" not found -> record skipped");
                continue;
            }
            Course c = new Course(code, title, year, instructor, theory, lab, students);
            instructor.addCourse(c);
            courses.add(c);
        }
    }

    /** Format: id, type, capacity, unavailablePeriods (FR-03). */
    private void readRooms(String path) {
        String file = "rooms.csv";
        List<String> lines = readLines(path);
        for (int i = 1; i < lines.size(); i++) {   // line 1 (index 0) is the header
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split(",", -1);
            if (f.length != 4) {   // FR-37; more fields: a "," inside a value
                warnings.add(file + ", line " + lineNo + ": " + f.length + " fields, 4 expected (no commas inside values) -> record skipped");
                continue;
            }
            String id = f[0].trim();
            if (id.isEmpty() || rooms.containsKey(id)) {
                warnings.add(file + ", line " + lineNo + ": empty or duplicate room id \"" + id + "\" -> record skipped");
                continue;
            }
            RoomType type;
            if (f[1].trim().equalsIgnoreCase("Classroom")) {
                type = RoomType.CLASSROOM;
            } else if (f[1].trim().equalsIgnoreCase("Laboratory")) {
                type = RoomType.LABORATORY;
            } else {
                warnings.add(file + ", line " + lineNo + ": invalid room type \"" + f[1].trim() + "\" -> record skipped");
                continue;
            }
            int capacity = parseNumber(f[2], 1, Integer.MAX_VALUE);
            if (capacity < 0) {   // FR-36
                warnings.add(file + ", line " + lineNo + ": invalid value \"" + f[2].trim() + "\" for capacity -> record skipped");
                continue;
            }
            List<TimeSlot> unavailable = parseSlots(f[3]);
            if (unavailable == null) {
                warnings.add(file + ", line " + lineNo + ": invalid unavailable periods \"" + f[3].trim() + "\" -> record skipped");
                continue;
            }
            rooms.put(id, new Room(id, type, capacity, unavailable));
        }
    }

    /** Format: course or session; request type; value; MANDATORY or PREFERRED (FR-04, SRS Q4). */
    private void readRequests(String path) {
        String file = "constraints.txt";
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split(";", -1);
            if (f.length != 4) {   // FR-37; more fields: a ";" inside a value
                warnings.add(file + ", line " + lineNo + ": " + f.length + " fields, 4 expected -> request ignored");
                continue;
            }

            // "SENG301-T" names a session; "SENG301" alone means its theory session (Q4)
            String target = f[0].trim();
            String code = target;
            SessionType sessionType = SessionType.THEORY;
            if (target.endsWith("-T")) {
                code = target.substring(0, target.length() - 2);
            } else if (target.endsWith("-L")) {
                code = target.substring(0, target.length() - 2);
                sessionType = SessionType.LAB;
            }
            Course course = findCourse(code);
            if (course == null) {   // FR-38
                warnings.add(file + ", line " + lineNo + ": course \"" + code + "\" not found -> request ignored");
                continue;
            }
            String sessionId = code + (sessionType == SessionType.THEORY ? "-T" : "-L");
            int hours = (sessionType == SessionType.THEORY) ? course.getTheoryHours() : course.getLabHours();

            RequestType type;
            try {
                type = RequestType.valueOf(f[1].trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                warnings.add(file + ", line " + lineNo + ": invalid request type \"" + f[1].trim() + "\" -> request ignored");
                continue;
            }
            if (hours == 0 && type != RequestType.LAB_BEFORE_THEORY) {   // e.g. SENG301-L when lab hours are 0
                warnings.add(file + ", line " + lineNo + ": session \"" + sessionId + "\" not found -> request ignored");
                continue;
            }

            String last = f[3].trim().toUpperCase(Locale.ROOT);
            if (!last.equals("MANDATORY") && !last.equals("PREFERRED")) {
                warnings.add(file + ", line " + lineNo + ": \"" + f[3].trim() + "\" is not MANDATORY or PREFERRED -> request ignored");
                continue;
            }
            boolean mandatory = last.equals("MANDATORY");

            boolean duplicate = false;
            for (SpecialRequest r : requests) {
                if (r.getType() == type && r.getCourse() == course
                        && (type == RequestType.LAB_BEFORE_THEORY || r.getSessionType() == sessionType)) {
                    duplicate = true;
                }
            }
            if (duplicate) {   // one request of each type per session, so the result is never ambiguous
                warnings.add(file + ", line " + lineNo + ": second " + type + " request for " + sessionId
                        + " -> request ignored");
                continue;
            }

            String value = f[2].trim();
            TimeSlot slot = null;
            Room room = null;
            if (type == RequestType.FIXED_TIME) {
                // exactly one block with start and end hour, e.g. "Wed 13-16"
                List<TimeSlot> slots = parseSlots(value);
                if (slots == null || !value.contains("-") || value.contains("|")) {
                    warnings.add(file + ", line " + lineNo + ": invalid fixed time \"" + value + "\" -> request ignored");
                    continue;
                }
                if (slots.size() != hours) {
                    warnings.add(file + ", line " + lineNo + ": fixed time \"" + value + "\" is " + slots.size()
                            + " hours, " + sessionId + " has " + hours + " hours -> request ignored");
                    continue;
                }
                slot = slots.get(0);
            } else if (type == RequestType.REQUIRED_ROOM) {
                room = rooms.get(value);
                if (room == null) {   // FR-38
                    warnings.add(file + ", line " + lineNo + ": room \"" + value + "\" not found -> request ignored");
                    continue;
                }
            }
            requests.add(new SpecialRequest(course, sessionType, type, mandatory, slot, room));
        }
    }

    /** Returns the course with the given code, or null. */
    private Course findCourse(String code) {
        for (Course c : courses) {
            if (c.getCode().equals(code)) {
                return c;
            }
        }
        return null;
    }

    /** Returns all lines of a UTF-8 file; a missing or unreadable file gives a warning. */
    private List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        String text;
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            try {
                text = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException e) {
                // not UTF-8: Notepad "ANSI" and Excel CSV files on Turkish Windows use Windows-1254
                text = new String(bytes, Charset.forName("windows-1254"));
                warnings.add(new File(path).getName() + ": not saved as UTF-8 -> read as Windows-1254 (Turkish)");
            }
        } catch (IOException e) {
            warnings.add(new File(path).getName() + ": could not be read (" + e.getMessage() + ")");
            return lines;
        }
        if (text.startsWith("\uFEFF")) {   // remove the BOM some editors add
            text = text.substring(1);
        }
        for (String line : text.split("\\r?\\n", -1)) {
            lines.add(line);
        }
        if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
            lines.remove(lines.size() - 1);   // the line break at the end of the file
        }
        return lines;
    }

    /**
     * Converts "Fri|Mon 09-12" into one TimeSlot per hour; a day alone means the whole day.
     * Returns an empty list for an empty text and null if the text is invalid.
     */
    private List<TimeSlot> parseSlots(String text) {
        List<TimeSlot> result = new ArrayList<>();
        if (text.trim().isEmpty()) {
            return result;
        }
        for (String part : text.split("\\|")) {
            String[] p = part.trim().split("\\s+");
            int day = -1;
            for (int d = 0; d < DAYS.length; d++) {
                if (DAYS[d].equalsIgnoreCase(p[0])) {
                    day = d;
                }
            }
            if (day < 0 || p.length > 2) {
                return null;
            }
            int from = FIRST_HOUR;
            int to = LAST_HOUR;
            if (p.length == 2) {
                String[] hours = p[1].split("-");
                if (hours.length != 2) {
                    return null;
                }
                from = parseNumber(hours[0], FIRST_HOUR, LAST_HOUR - 1);
                to = parseNumber(hours[1], FIRST_HOUR + 1, LAST_HOUR);
                if (from < 0 || to < 0 || from >= to) {
                    return null;
                }
            }
            for (int h = from; h < to; h++) {
                result.add(new TimeSlot(day, h - FIRST_HOUR));
            }
        }
        return result;
    }

    /** Returns the whole number in text if it is between min and max, otherwise -1 (FR-36). */
    private int parseNumber(String text, int min, int max) {
        try {
            int n = Integer.parseInt(text.trim());
            return (n >= min && n <= max) ? n : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public List<Course> getCourses() {
        return courses;
    }

    public Map<String, Instructor> getInstructors() {
        return instructors;
    }

    public Map<String, Room> getRooms() {
        return rooms;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
