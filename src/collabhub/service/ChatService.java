package collabhub.service;

import collabhub.data.DataStore;
import collabhub.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Direct messages and project team chats. */
public class ChatService {
    private final DataStore db;

    public ChatService(DataStore db) { this.db = db; }

    /** Find or create the 1:1 conversation between two users. */
    public Conversation directWith(User me, User other) {
        for (Conversation c : db.conversations()) {
            if (c.getType() == Conversation.Type.DIRECT
                    && c.getParticipants().contains(me.getId())
                    && c.getParticipants().contains(other.getId())) return c;
        }
        Conversation c = new Conversation(db.newId("c"), Conversation.Type.DIRECT);
        c.getParticipants().add(me.getId());
        c.getParticipants().add(other.getId());
        db.addConversation(c);
        db.save();
        return c;
    }

    /** Find or create the team chat of a project. */
    public Conversation teamChatFor(Project p) {
        for (Conversation c : db.conversations()) {
            if (c.getType() == Conversation.Type.TEAM && p.getId().equals(c.getProjectId())) return c;
        }
        Conversation c = new Conversation(db.newId("c"), Conversation.Type.TEAM);
        c.setProjectId(p.getId());
        db.addConversation(c);
        db.save();
        return c;
    }

    public void send(User sender, Conversation c, String text) {
        if (text == null || text.trim().isEmpty()) return;
        db.addMessage(new Message(db.newId("m"), c.getId(), sender.getId(), text.trim()));
        c.markRead(sender.getId());
        db.save();
    }

    public void sendDirect(User from, User to, String text) {
        send(from, directWith(from, to), text);
    }

    /** Announcement inside a team chat, attributed to the owner. */
    public void sendSystemToTeam(Project p, String text) {
        User owner = db.user(p.getOwnerId());
        if (owner != null) send(owner, teamChatFor(p), text);
    }

    /** All conversations visible to the user, most recent activity first. */
    public List<Conversation> conversationsFor(User me, List<Project> myTeamProjects) {
        List<Conversation> out = new ArrayList<>();
        for (Conversation c : db.conversations()) {
            if (c.getType() == Conversation.Type.DIRECT) {
                if (c.getParticipants().contains(me.getId())) out.add(c);
            } else {
                Project p = db.project(c.getProjectId());
                if (p != null && (p.getOwnerId().equals(me.getId()) || p.getMemberIds().contains(me.getId()))) out.add(c);
            }
        }
        out.sort(Comparator.comparingLong((Conversation c) -> {
            Message last = db.lastMessage(c.getId());
            return last == null ? 0 : last.getSentAt();
        }).reversed());
        return out;
    }

    public boolean canAccess(User me, Conversation c) {
        if (c.getType() == Conversation.Type.DIRECT) return c.getParticipants().contains(me.getId());
        Project p = db.project(c.getProjectId());
        return p != null && (p.getOwnerId().equals(me.getId()) || p.getMemberIds().contains(me.getId()));
    }

    public User otherParticipant(Conversation c, User me) {
        for (String id : c.getParticipants()) {
            if (!id.equals(me.getId())) return db.user(id);
        }
        return null;
    }

    public String title(Conversation c, User me) {
        if (c.getType() == Conversation.Type.TEAM) {
            Project p = db.project(c.getProjectId());
            return p == null ? "Team chat" : p.getTitle();
        }
        User other = otherParticipant(c, me);
        return other == null ? "Conversation" : other.getName();
    }

    public long unreadCount(Conversation c, User me) {
        long read = c.lastReadOf(me.getId());
        return db.messages(c.getId()).stream()
                .filter(m -> !m.getSenderId().equals(me.getId()) && m.getSentAt() > read)
                .count();
    }

    public long totalUnread(User me) {
        long n = 0;
        for (Conversation c : conversationsFor(me, null)) n += unreadCount(c, me);
        return n;
    }
}
