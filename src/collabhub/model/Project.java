package collabhub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A project idea / research proposal published by a student. */
public class Project implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        OPEN("Open for collaborators"),
        IN_PROGRESS("In progress"),
        COMPLETED("Completed");
        public final String label;
        Status(String label) { this.label = label; }
    }

    public static final List<String> CATEGORIES = Arrays.asList(
            "Artificial Intelligence", "Web Development", "Mobile App", "Data Science",
            "IoT & Hardware", "Robotics", "Research", "Entrepreneurship",
            "Game Development", "Cybersecurity", "Other");

    private String id;
    private String ownerId;
    private String title;
    private String category;
    private String description;
    private String objectives;
    private String requirements;      // collaboration requirements
    private List<String> requiredSkills = new ArrayList<>();
    private List<String> roles = new ArrayList<>();
    private int teamSize = 4;         // total including owner
    private List<String> memberIds = new ArrayList<>(); // excluding owner
    private Status status = Status.OPEN;
    private long createdAt;

    public Project() {}

    public Project(String id, String ownerId, String title) {
        this.id = id;
        this.ownerId = ownerId;
        this.title = title;
        this.createdAt = System.currentTimeMillis();
    }

    public int filledPositions() { return memberIds.size() + 1; }
    public int openPositions() { return Math.max(0, teamSize - filledPositions()); }
    public boolean isFull() { return openPositions() == 0; }

    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category == null ? "Other" : category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String description) { this.description = description; }
    public String getObjectives() { return objectives == null ? "" : objectives; }
    public void setObjectives(String objectives) { this.objectives = objectives; }
    public String getRequirements() { return requirements == null ? "" : requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }
    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }
    public List<String> getMemberIds() { return memberIds; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
