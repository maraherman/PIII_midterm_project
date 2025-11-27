package forum.model;
import java.util.ArrayList;
import java.util.List;

public class Question implements Identifiable, Printable {
    private final long id;
    private final String subjectCode;
    private final String title;
    private final List<Post> posts = new ArrayList<>();

    public Question(long id, String subjectCode, String title) {
        this.id = id;
        this.subjectCode = subjectCode;
        this.title = title;
    }
    @Override
    public long getId() {
        return id;
    }
    public String getSubjectCode() {
        return subjectCode;
    }
    public String getTitle() {
        return title;
    }
    public List<Post> getPosts() {
        return posts;
    }
    public void addPost(Post post) {
        posts.add(post);
    }
    @Override
    public String toPrettyString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Thread #").append(id)
                .append(" [").append(subjectCode).append("] ")
                .append(title).append("\n");
        for (Post p : posts) {
            sb.append("  - ").append(p.toPrettyString()).append("\n");
        }

        return sb.toString();
    }
    @Override
    public String toString() {
        return toPrettyString();
    }
}
