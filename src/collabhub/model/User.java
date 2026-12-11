package collabhub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** A student account with academic background, skills and interests. */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String email;
    private String passwordHash;
    private String salt;
    private String university;
    private String department;
    private String year;
    private String bio;
    private List<String> skills = new ArrayList<>();
    private List<String> interests = new ArrayList<>();
    private List<String> achievements = new ArrayList<>();
    private long joinedAt;

    public User() {}

    public User(String id, String name, String email, String passwordHash, String salt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.joinedAt = System.currentTimeMillis();
    }

    public String initials() {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, parts.length); i++) {
            if (!parts[i].isEmpty()) sb.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public void setCredentials(String passwordHash, String salt) {
        this.passwordHash = passwordHash;
        this.salt = salt;
    }
    public String getUniversity() { return university == null ? "" : university; }
    public void setUniversity(String university) { this.university = university; }
    public String getDepartment() { return department == null ? "" : department; }
    public void setDepartment(String department) { this.department = department; }
    public String getYear() { return year == null ? "" : year; }
    public void setYear(String year) { this.year = year; }
    public String getBio() { return bio == null ? "" : bio; }
    public void setBio(String bio) { this.bio = bio; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
    public List<String> getAchievements() { return achievements; }
    public void setAchievements(List<String> achievements) { this.achievements = achievements; }
    public long getJoinedAt() { return joinedAt; }

    /** "CSE, University of Dhaka" style subtitle. */
    public String affiliation() {
        StringBuilder sb = new StringBuilder();
        if (!getDepartment().isEmpty()) sb.append(getDepartment());
        if (!getUniversity().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(getUniversity());
        }
        return sb.length() == 0 ? "Student" : sb.toString();
    }
}
