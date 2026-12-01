import java.util.ArrayList;
import java.util.List;

/**
 * Stores one course and creates its theory and laboratory sessions.
 */
public class Course {

    private String code;
    private String title;
    private int year;
    private Instructor instructor;
    private int theoryHours;
    private int labHours;
    private int students;
    private List<Session> sessions;

    public Course(String code, String title, int year, Instructor instructor,
                  int theoryHours, int labHours, int students) {
        this.code = code;
        this.title = title;
        this.year = year;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.students = students;
        this.sessions = new ArrayList<>();
        createSessions();
    }

    /** Creates one THEORY session if theoryHours > 0 and one LAB session if labHours > 0 (FR-08). */
    private void createSessions() {
        if (theoryHours > 0) {
            sessions.add(new Session(this, SessionType.THEORY, theoryHours));
        }
        if (labHours > 0) {
            sessions.add(new Session(this, SessionType.LAB, labHours));
        }
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public int getTheoryHours() {
        return theoryHours;
    }

    public int getLabHours() {
        return labHours;
    }

    public int getStudents() {
        return students;
    }

    public List<Session> getSessions() {
        return sessions;
    }
}
