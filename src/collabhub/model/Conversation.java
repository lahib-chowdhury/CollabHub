package collabhub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A direct conversation between two students, or a project team chat. */
public class Conversation implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { DIRECT, TEAM }

    private String id;
    private Type type;
    private String projectId;                 // for TEAM chats
    private List<String> participants = new ArrayList<>(); // for DIRECT chats
    private Map<String, Long> lastRead = new HashMap<>();  // userId -> timestamp

    public Conversation() {}

    public Conversation(String id, Type type) {
        this.id = id;
        this.type = type;
    }

    public String getId() { return id; }
    public Type getType() { return type; }
    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
    public List<String> getParticipants() { return participants; }
    public Map<String, Long> getLastRead() { return lastRead; }

    public void markRead(String userId) {
        lastRead.put(userId, System.currentTimeMillis());
    }

    public long lastReadOf(String userId) {
        Long t = lastRead.get(userId);
        return t == null ? 0L : t;
    }
}
