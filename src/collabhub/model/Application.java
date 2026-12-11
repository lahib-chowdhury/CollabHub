package collabhub.model;

import java.io.Serializable;

/** A request from a student to join a project. */
public class Application implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        PENDING("Pending"), ACCEPTED("Accepted"), REJECTED("Declined"), WITHDRAWN("Withdrawn");
        public final String label;
        Status(String label) { this.label = label; }
    }

    private String id;
    private String projectId;
    private String applicantId;
    private String role;
    private String message;
    private Status status = Status.PENDING;
    private long createdAt;
    private long decidedAt;

    public Application() {}

    public Application(String id, String projectId, String applicantId, String role, String message) {
        this.id = id;
        this.projectId = projectId;
        this.applicantId = applicantId;
        this.role = role;
        this.message = message;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public String getApplicantId() { return applicantId; }
    public String getRole() { return role == null ? "Any role" : role; }
    public String getMessage() { return message == null ? "" : message; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public long getDecidedAt() { return decidedAt; }
    public void setDecidedAt(long decidedAt) { this.decidedAt = decidedAt; }
}
