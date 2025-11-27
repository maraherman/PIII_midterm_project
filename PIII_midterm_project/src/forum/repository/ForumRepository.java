package forum.repository;

import forum.exceptions.SubjectNotFound;
import forum.exceptions.ThreadNotFound;
import forum.model.Post;
import forum.model.Question;
import forum.model.Subject;

import java.time.LocalDateTime;
import java.util.*;

public class ForumRepository {

    private final Map<String, Subject> subjectsByCode = new HashMap<>();
    private final List<Question> threads = new ArrayList<>();
    private long nextThreadId = 1;
    private long nextPostId = 1;

    public void recalculateIds() {
        long maxThreadId = 0;
        long maxPostId = 0;
        for (Question t : threads) {
            if (t.getId() > maxThreadId) {
                maxThreadId = t.getId();
            }
            for (Post p : t.getPosts()) {
                if (p.getId() > maxPostId) {
                    maxPostId = p.getId();
                }
            }
        }
        this.nextThreadId = maxThreadId + 1;
        this.nextPostId = maxPostId + 1;
    }

    public void addSubject(Subject subject) {
        subjectsByCode.put(subject.getCode(), subject);
    }

    public List<Subject> getAllSubjects() {
        return new ArrayList<>(subjectsByCode.values());
    }

    public Subject getSubjectByCode(String code) throws SubjectNotFound {
        Subject s = subjectsByCode.get(code);
        if (s == null) {
            System.out.println("Subject with code '" + code + "' was not found in the repository.");
            if (subjectsByCode.isEmpty()) {
                System.out.println(">> There are currently no subjects stored.");
            } else {
                System.out.println(">> Available subject codes: " + subjectsByCode.keySet());
            }
            throw new SubjectNotFound(code);
        }
        return s;
    }

    public List<Question> getThreadsForSubject(String subjectCode) {
        List<Question> result = new ArrayList<>();
        for (Question t : threads) {
            if (t.getSubjectCode().equalsIgnoreCase(subjectCode)) {
                result.add(t);
            }
        }
        return result;
    }

    public Question createThread(String subjectCode, String title, String content) throws SubjectNotFound {
        try {
            getSubjectByCode(subjectCode);
        } catch (SubjectNotFound e) {
            System.out.println(e.getMessage());
            System.out.println(">> Thread was NOT created because the subject does not exist.");
            throw e;
        }

        Question thread = new Question(nextThreadId++, subjectCode, title);
        Post firstPost = new Post(nextPostId++, "ANONYMOUS", content, LocalDateTime.now());
        thread.addPost(firstPost);
        threads.add(thread);
        return thread;
    }

    public Post replyToThread(long threadId, String authorType, String content) throws ThreadNotFound {
        Question thread;
        try {
            thread = findThreadById(threadId);
        } catch (ThreadNotFound e) {
            System.out.println(e.getMessage());
            System.out.println(">> Reply was NOT added because the thread does not exist.");
            throw e;
        }

        Post reply = new Post(nextPostId++, authorType, content, LocalDateTime.now());
        thread.addPost(reply);
        return reply;
    }

    public List<Question> getAllThreads() {
        return threads;
    }

    public Question findThreadById(long id) throws ThreadNotFound {
        for (Question t : threads) {
            if (t.getId() == id) {
                return t;
            }
        }
        System.out.println("Thread with id " + id + " was not found in the repository.");
        if (threads.isEmpty()) {
            System.out.println(">> There are currently no threads.");
        } else {
            System.out.print(">> Existing thread ids: ");
            for (Question t : threads) {
                System.out.print(t.getId() + " ");
            }
            System.out.println();
        }
        throw new ThreadNotFound(id);
    }
}
