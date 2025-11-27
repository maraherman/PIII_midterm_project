package forum.storage;

import forum.model.Post;
import forum.model.Question;
import forum.model.Subject;
import forum.repository.ForumRepository;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FileStorage {

    private final String subjectsFile;
    private final String threadsFile;

    public FileStorage(String subjectsFile, String threadsFile) {
        this.subjectsFile = subjectsFile;
        this.threadsFile = threadsFile;
    }

    public void loadData(ForumRepository repo) throws IOException {
        loadSubjects(repo);
        loadThreads(repo);
        repo.recalculateIds();
    }

    private void loadSubjects(ForumRepository repo) throws IOException {
        File file = new File(subjectsFile);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    Subject s = new Subject(parts[0], parts[1], parts[2]);
                    repo.addSubject(s);
                }
            }
        }
    }

    private void loadThreads(ForumRepository repo) throws IOException {
        File file = new File(threadsFile);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            Question currentThread = null;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 0) continue;

                if ("THREAD".equals(parts[0])) {
                    long id = Long.parseLong(parts[1]);
                    String subjectCode = parts[2];
                    String title = parts[3];
                    currentThread = new Question(id, subjectCode, title);
                    repo.getAllThreads().add(currentThread);
                } else if ("POST".equals(parts[0]) && currentThread != null) {
                    long id = Long.parseLong(parts[1]);
                    String authorType = parts[2];
                    String content = parts[3];
                    LocalDateTime createdAt;
                    try {
                        createdAt = LocalDateTime.parse(parts[4]);
                    } catch (DateTimeParseException e) {
                        createdAt = LocalDateTime.now();
                    }
                    Post p = new Post(id, authorType, content, createdAt);
                    currentThread.addPost(p);
                }
            }
        }
    }

    public void saveData(ForumRepository repo) throws IOException {
        saveSubjects(repo.getAllSubjects());
        saveThreads(repo.getAllThreads());
    }

    private void saveSubjects(List<Subject> subjects) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(subjectsFile))) {
            for (Subject s : subjects) {
                String line = s.getCode() + "|" + s.getName() + "|" + s.getProfessorName();
                bw.write(line);
                bw.newLine();
            }
        }
    }

    private void saveThreads(List<Question> threads) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(threadsFile))) {
            for (Question t : threads) {
                bw.write("THREAD|" + t.getId() + "|" + t.getSubjectCode() + "|" + t.getTitle());
                bw.newLine();
                for (Post p : t.getPosts()) {
                    bw.write("POST|" + p.getId() + "|" + p.getAuthorType() + "|" +
                            p.getContent() + "|" + p.getCreatedAt());
                    bw.newLine();
                }
            }
        }
    }
}
