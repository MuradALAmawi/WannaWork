package Pro.WannaWork;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public final String fromUserId;
    public final String toUserId;
    public final String content;
    public final LocalDateTime sentAt;
    public final MessageType type;

    public enum MessageType {
        USER_TO_USER,
        SUPPORT_REQUEST,
        SUPPORT_RESPONSE
    }

    public Message(String fromUserId, String toUserId, String content) {
        this.id = UUID.randomUUID().toString();
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
        this.type = MessageType.USER_TO_USER;
    }

    public Message(String fromUserId, String toUserId, String content, MessageType type) {
        this.id = UUID.randomUUID().toString();
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
        this.type = type;
    }

    public String getFormattedTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
        return sentAt.format(formatter);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", getFormattedTime(), fromUserId, content);
    }
}