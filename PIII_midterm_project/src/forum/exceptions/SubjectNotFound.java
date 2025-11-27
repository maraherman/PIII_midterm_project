package forum.exceptions;

public class SubjectNotFound extends Exception {
    public SubjectNotFound(String code) {
        super("Subject with code '" + code + "' not found.");
    }
}
