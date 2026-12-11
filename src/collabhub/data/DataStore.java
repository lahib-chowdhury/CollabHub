package collabhub.data;

import collabhub.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central in-memory database persisted to a human-readable JSON file at
 * ~/.collabhub/data.json (override with -Dcollabhub.home=/path).
 * Pure Java: atomic writes via temp file + move, no external dependencies.
 */
public class DataStore {
    private static final long SCHEMA_VERSION = 1;

    private final Path file;
    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private final Map<String, Application> applications = new LinkedHashMap<>();
    private final Map<String, Conversation> conversations = new LinkedHashMap<>();
    private final List<Message> messages = new ArrayList<>();

    public DataStore(Path home) {
        this.file = home.resolve("data.json");
        load();
        if (users.isEmpty()) {
            SeedData.install(this);
            save();
        }
    }

    public static Path defaultHome() {
        String override = System.getProperty("collabhub.home");
        if (override != null && !override.trim().isEmpty()) return Paths.get(override);
        return Paths.get(System.getProperty("user.home"), ".collabhub");
    }

    public Path getFile() { return file; }

    // ---------- Accessors ----------

    public Collection<User> users() { return users.values(); }
    public User user(String id) { return users.get(id); }

    public User userByEmail(String email) {
        if (email == null) return null;
        String e = email.trim().toLowerCase(Locale.ROOT);
        return users.values().stream()
                .filter(u -> u.getEmail().toLowerCase(Locale.ROOT).equals(e))
                .findFirst().orElse(null);
    }

    public void addUser(User u) { users.put(u.getId(), u); }

    public Collection<Project> projects() { return projects.values(); }
    public Project project(String id) { return projects.get(id); }
    public void addProject(Project p) { projects.put(p.getId(), p); }

    public Collection<Application> applications() { return applications.values(); }
    public Application application(String id) { return applications.get(id); }
    public void addApplication(Application a) { applications.put(a.getId(), a); }

    public List<Application> applicationsForProject(String projectId) {
        return applications.values().stream()
                .filter(a -> a.getProjectId().equals(projectId))
                .sorted(Comparator.comparingLong(Application::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public List<Application> applicationsByUser(String userId) {
        return applications.values().stream()
                .filter(a -> a.getApplicantId().equals(userId))
                .sorted(Comparator.comparingLong(Application::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public Collection<Conversation> conversations() { return conversations.values(); }
    public Conversation conversation(String id) { return conversations.get(id); }
    public void addConversation(Conversation c) { conversations.put(c.getId(), c); }

    public List<Message> messages(String conversationId) {
        return messages.stream()
                .filter(m -> m.getConversationId().equals(conversationId))
                .sorted(Comparator.comparingLong(Message::getSentAt))
                .collect(Collectors.toList());
    }

    public void addMessage(Message m) { messages.add(m); }

    public Message lastMessage(String conversationId) {
        Message last = null;
        for (Message m : messages) {
            if (m.getConversationId().equals(conversationId)
                    && (last == null || m.getSentAt() >= last.getSentAt())) last = m;
        }
        return last;
    }

    public String newId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // ---------- Persistence ----------

    public synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("schema", SCHEMA_VERSION);
            root.put("users", users.values().stream().map(DataStore::userToJson).collect(Collectors.toList()));
            root.put("projects", projects.values().stream().map(DataStore::projectToJson).collect(Collectors.toList()));
            root.put("applications", applications.values().stream().map(DataStore::applicationToJson).collect(Collectors.toList()));
            root.put("conversations", conversations.values().stream().map(DataStore::conversationToJson).collect(Collectors.toList()));
            root.put("messages", messages.stream().map(DataStore::messageToJson).collect(Collectors.toList()));
            Path tmp = file.resolveSibling("data.json.tmp");
            Files.write(tmp, Json.write(root).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new RuntimeException("Could not save data to " + file + ": " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!Files.exists(file)) return;
        try {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            Map<String, Object> root = Json.parseObject(text);
            for (Object o : Json.arr(root, "users")) users.put(((Map<String, Object>) o).get("id").toString(), userFromJson((Map<String, Object>) o));
            for (Object o : Json.arr(root, "projects")) projects.put(((Map<String, Object>) o).get("id").toString(), projectFromJson((Map<String, Object>) o));
            for (Object o : Json.arr(root, "applications")) applications.put(((Map<String, Object>) o).get("id").toString(), applicationFromJson((Map<String, Object>) o));
            for (Object o : Json.arr(root, "conversations")) conversations.put(((Map<String, Object>) o).get("id").toString(), conversationFromJson((Map<String, Object>) o));
            for (Object o : Json.arr(root, "messages")) messages.add(messageFromJson((Map<String, Object>) o));
        } catch (Exception ex) {
            // Corrupt file: keep a backup and start fresh rather than crashing.
            try {
                Files.copy(file, file.resolveSibling("data.corrupt." + System.currentTimeMillis() + ".json"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {}
            users.clear(); projects.clear(); applications.clear(); conversations.clear(); messages.clear();
        }
    }

    // ---------- JSON mapping ----------

    private static Map<String, Object> userToJson(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("name", u.getName());
        m.put("email", u.getEmail());
        m.put("passwordHash", u.getPasswordHash());
        m.put("salt", u.getSalt());
        m.put("university", u.getUniversity());
        m.put("department", u.getDepartment());
        m.put("year", u.getYear());
        m.put("bio", u.getBio());
        m.put("skills", u.getSkills());
        m.put("interests", u.getInterests());
        m.put("achievements", u.getAchievements());
        m.put("joinedAt", u.getJoinedAt());
        return m;
    }

    private static User userFromJson(Map<String, Object> m) {
        User u = new User(Json.str(m, "id", ""), Json.str(m, "name", ""), Json.str(m, "email", ""),
                Json.str(m, "passwordHash", ""), Json.str(m, "salt", ""));
        u.setUniversity(Json.str(m, "university", ""));
        u.setDepartment(Json.str(m, "department", ""));
        u.setYear(Json.str(m, "year", ""));
        u.setBio(Json.str(m, "bio", ""));
        u.setSkills(Json.strList(m, "skills"));
        u.setInterests(Json.strList(m, "interests"));
        u.setAchievements(Json.strList(m, "achievements"));
        return u;
    }

    private static Map<String, Object> projectToJson(Project p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("ownerId", p.getOwnerId());
        m.put("title", p.getTitle());
        m.put("category", p.getCategory());
        m.put("description", p.getDescription());
        m.put("objectives", p.getObjectives());
        m.put("requirements", p.getRequirements());
        m.put("requiredSkills", p.getRequiredSkills());
        m.put("roles", p.getRoles());
        m.put("teamSize", p.getTeamSize());
        m.put("memberIds", p.getMemberIds());
        m.put("status", p.getStatus().name());
        m.put("createdAt", p.getCreatedAt());
        return m;
    }

    private static Project projectFromJson(Map<String, Object> m) {
        Project p = new Project(Json.str(m, "id", ""), Json.str(m, "ownerId", ""), Json.str(m, "title", ""));
        p.setCategory(Json.str(m, "category", "Other"));
        p.setDescription(Json.str(m, "description", ""));
        p.setObjectives(Json.str(m, "objectives", ""));
        p.setRequirements(Json.str(m, "requirements", ""));
        p.setRequiredSkills(Json.strList(m, "requiredSkills"));
        p.setRoles(Json.strList(m, "roles"));
        p.setTeamSize(Json.integer(m, "teamSize", 4));
        p.getMemberIds().addAll(Json.strList(m, "memberIds"));
        try { p.setStatus(Project.Status.valueOf(Json.str(m, "status", "OPEN"))); }
        catch (IllegalArgumentException ex) { p.setStatus(Project.Status.OPEN); }
        p.setCreatedAt(Json.lng(m, "createdAt", System.currentTimeMillis()));
        return p;
    }

    private static Map<String, Object> applicationToJson(Application a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("projectId", a.getProjectId());
        m.put("applicantId", a.getApplicantId());
        m.put("role", a.getRole());
        m.put("message", a.getMessage());
        m.put("status", a.getStatus().name());
        m.put("createdAt", a.getCreatedAt());
        m.put("decidedAt", a.getDecidedAt());
        return m;
    }

    private static Application applicationFromJson(Map<String, Object> m) {
        Application a = new Application(Json.str(m, "id", ""), Json.str(m, "projectId", ""),
                Json.str(m, "applicantId", ""), Json.str(m, "role", "Any role"), Json.str(m, "message", ""));
        try { a.setStatus(Application.Status.valueOf(Json.str(m, "status", "PENDING"))); }
        catch (IllegalArgumentException ex) { a.setStatus(Application.Status.PENDING); }
        a.setDecidedAt(Json.lng(m, "decidedAt", 0));
        return a;
    }

    private static Map<String, Object> conversationToJson(Conversation c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("type", c.getType().name());
        m.put("projectId", c.getProjectId());
        m.put("participants", c.getParticipants());
        Map<String, Object> reads = new LinkedHashMap<>();
        c.getLastRead().forEach(reads::put);
        m.put("lastRead", reads);
        return m;
    }

    private static Conversation conversationFromJson(Map<String, Object> m) {
        Conversation c = new Conversation(Json.str(m, "id", ""),
                "TEAM".equals(Json.str(m, "type", "DIRECT")) ? Conversation.Type.TEAM : Conversation.Type.DIRECT);
        c.setProjectId(Json.str(m, "projectId", null));
        c.getParticipants().addAll(Json.strList(m, "participants"));
        for (Map.Entry<String, Object> e : Json.obj(m, "lastRead").entrySet()) {
            if (e.getValue() instanceof Number) c.getLastRead().put(e.getKey(), ((Number) e.getValue()).longValue());
        }
        return c;
    }

    private static Map<String, Object> messageToJson(Message msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", msg.getId());
        m.put("conversationId", msg.getConversationId());
        m.put("senderId", msg.getSenderId());
        m.put("text", msg.getText());
        m.put("sentAt", msg.getSentAt());
        return m;
    }

    private static Message messageFromJson(Map<String, Object> m) {
        Message msg = new Message(Json.str(m, "id", ""), Json.str(m, "conversationId", ""),
                Json.str(m, "senderId", ""), Json.str(m, "text", ""));
        msg.setSentAt(Json.lng(m, "sentAt", System.currentTimeMillis()));
        return msg;
    }
}
