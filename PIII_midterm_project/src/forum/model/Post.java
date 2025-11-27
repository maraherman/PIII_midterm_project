package forum.model;
import java.time.LocalDateTime;
public class Post implements Identifiable, Printable {

    private final long id;
    private final String authorType;
    private final String content;
    private final LocalDateTime createdAt;

    public Post(long id, String authorType, String content, LocalDateTime createdAt) {
        this.id = id;
        this.authorType = authorType;
        this.content = content;
        this.createdAt = createdAt;
    }

    @Override
    public long getId() {
        return id;
    }

    public String getAuthorType() {
        return authorType;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toPrettyString() {
        return "[" + createdAt + "] (" + authorType + "): " + content;
    }

    @Override
    public String toString() {
        return toPrettyString();
    }
}
