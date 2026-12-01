/**
 * Records a session that could not be placed, with its problem type and reason.
 */
public class UnscheduledSession {

    private Session session;
    private ProblemType problemType;
    private String reason;

    public UnscheduledSession(Session session, ProblemType problemType, String reason) {
        this.session = session;
        this.problemType = problemType;
        this.reason = reason;
    }

    public Session getSession() {
        return session;
    }

    public ProblemType getProblemType() {
        return problemType;
    }

    public String getReason() {
        return reason;
    }
}
