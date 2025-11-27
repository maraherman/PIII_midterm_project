package forum.exceptions;

public class ThreadNotFound extends Exception {
    public ThreadNotFound(long id) {
        super("Thread with id " + id + " not found.");
    }
}
