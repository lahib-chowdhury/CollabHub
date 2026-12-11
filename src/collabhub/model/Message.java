package collabhub.model;

import java.io.Serializable;

/** A single chat message inside a conversation. */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String conversationId;
    private String senderId;
    private String text;
    private long sentAt;

    public Message() {}

    public Message(String id, String conversationId, String senderId, String text) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.text = text;
        this.sentAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getConversationId() { return conversationId; }
    public String getSenderId() { return senderId; }
    public String getText() { return text; }
    public long getSentAt() { return sentAt; }
    public void setSentAt(long sentAt) { this.sentAt = sentAt; }
}
