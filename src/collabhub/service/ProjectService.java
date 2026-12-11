package collabhub.service;

import collabhub.data.DataStore;
import collabhub.model.Project;
import collabhub.model.User;

import java.util.*;
import java.util.stream.Collectors;

/** Publishing, editing, searching and skill-based matching of projects. */
public class ProjectService {
    private final DataStore db;

    public ProjectService(DataStore db) { this.db = db; }

    public Project publish(User owner, String title, String category, String description,
                           String objectives, String requirements,
                           List<String> requiredSkills, List<String> roles, int teamSize) {
        validate(title, description, teamSize);
        Project p = new Project(db.newId("p"), owner.getId(), title.trim());
        p.setCategory(category);
        p.setDescription(description.trim());
        p.setObjectives(objectives.trim());
        p.setRequirements(requirements.trim());
        p.setRequiredSkills(requiredSkills);
        p.setRoles(roles);
        p.setTeamSize(teamSize);
        db.addProject(p);
        db.save();
        return p;
    }

    public void update(Project p, String title, String category, String description,
                       String objectives, String requirements,
                       List<String> requiredSkills, List<String> roles, int teamSize, Project.Status status) {
        validate(title, description, teamSize);
        if (teamSize < p.filledPositions())
            throw new IllegalArgumentException("Team size cannot be smaller than the current team ("
                    + p.filledPositions() + " members).");
        p.setTitle(title.trim());
        p.setCategory(category);
        p.setDescription(description.trim());
        p.setObjectives(objectives.trim());
        p.setRequirements(requirements.trim());
        p.setRequiredSkills(requiredSkills);
        p.setRoles(roles);
        p.setTeamSize(teamSize);
        p.setStatus(status);
        db.save();
    }

    private void validate(String title, String description, int teamSize) {
        if (title == null || title.trim().length() < 5)
            throw new IllegalArgumentException("Title must be at least 5 characters.");
        if (description == null || description.trim().length() < 30)
            throw new IllegalArgumentException("Description must be at least 30 characters — tell people what you're building.");
        if (teamSize < 2 || teamSize > 20)
            throw new IllegalArgumentException("Team size must be between 2 and 20.");
    }

    public void delete(Project p) {
        // Remove project, its applications and team conversation.
        db.projects().removeIf(x -> x.getId().equals(p.getId()));
        db.applications().removeIf(a -> a.getProjectId().equals(p.getId()));
        db.conversations().removeIf(c -> p.getId().equals(c.getProjectId()));
        db.save();
    }

    /** Projects owned by the user, newest first. */
    public List<Project> ownedBy(String userId) {
        return db.projects().stream()
                .filter(p -> p.getOwnerId().equals(userId))
                .sorted(Comparator.comparingLong(Project::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    /** Projects the user has joined as a member (not owner). */
    public List<Project> joinedBy(String userId) {
        return db.projects().stream()
                .filter(p -> p.getMemberIds().contains(userId))
                .sorted(Comparator.comparingLong(Project::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public boolean isTeamMember(Project p, String userId) {
        return p.getOwnerId().equals(userId) || p.getMemberIds().contains(userId);
    }

    /**
     * Search + filter. Query matches title, description, skills, category and owner name.
     * Results are ranked: skill match with the viewer first, then recency.
     */
    public List<Project> discover(User viewer, String query, String category, boolean openOnly, boolean matchMySkills) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Project> result = new ArrayList<>();
        for (Project p : db.projects()) {
            if (p.getOwnerId().equals(viewer.getId())) continue; // discovery shows other students' projects
            if (category != null && !category.equals("All categories") && !p.getCategory().equals(category)) continue;
            if (openOnly && (p.getStatus() != Project.Status.OPEN || p.isFull())) continue;
            if (matchMySkills && matchCount(p, viewer) == 0) continue;
            if (!q.isEmpty() && !haystack(p).contains(q)) continue;
            result.add(p);
        }
        result.sort(Comparator
                .comparingInt((Project p) -> matchCount(p, viewer)).reversed()
                .thenComparing(Comparator.comparingLong(Project::getCreatedAt).reversed()));
        return result;
    }

    private String haystack(Project p) {
        User owner = db.user(p.getOwnerId());
        return (p.getTitle() + " " + p.getDescription() + " " + p.getCategory() + " "
                + String.join(" ", p.getRequiredSkills()) + " " + String.join(" ", p.getRoles()) + " "
                + (owner == null ? "" : owner.getName())).toLowerCase(Locale.ROOT);
    }

    /** Number of required skills the user has (case-insensitive). */
    public int matchCount(Project p, User u) {
        Set<String> mine = new HashSet<>();
        for (String s : u.getSkills()) mine.add(s.toLowerCase(Locale.ROOT));
        int n = 0;
        for (String s : p.getRequiredSkills()) if (mine.contains(s.toLowerCase(Locale.ROOT))) n++;
        return n;
    }

    public int matchPercent(Project p, User u) {
        if (p.getRequiredSkills().isEmpty()) return 0;
        return Math.round(100f * matchCount(p, u) / p.getRequiredSkills().size());
    }

    /** Best open projects for the dashboard, ranked by skill overlap then interests. */
    public List<Project> recommendedFor(User u, int limit) {
        return db.projects().stream()
                .filter(p -> !isTeamMember(p, u.getId()))
                .filter(p -> p.getStatus() == Project.Status.OPEN && !p.isFull())
                .sorted(Comparator
                        .comparingInt((Project p) -> matchCount(p, u)).reversed()
                        .thenComparing(Comparator.comparingLong(Project::getCreatedAt).reversed()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Project> newest(int limit) {
        return db.projects().stream()
                .sorted(Comparator.comparingLong(Project::getCreatedAt).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}
