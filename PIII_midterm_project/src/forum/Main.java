package forum;

import forum.exceptions.SubjectNotFound;
import forum.exceptions.ThreadNotFound;
import forum.model.Question;
import forum.model.Subject;
import forum.repository.ForumRepository;
import forum.storage.FileStorage;
import forum.util.InputValidator;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private enum UserRole {
        STUDENT,
        PROFESSOR
    }

    public static void main(String[] args) {

        UserRole role = parseUserRole(args);
        System.out.println("Starting Student Forum as: " + role);

        ForumRepository repo = new ForumRepository();
        FileStorage storage = new FileStorage("subjects.txt", "threads.txt");

        try {
            storage.loadData(repo);
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
            System.out.println(">> The forum will start with empty data.");
        }

        if (repo.getAllSubjects().isEmpty()) {
            repo.addSubject(new Subject("OOP", "Object Oriented Programming", "Dr. Popescu"));
            repo.addSubject(new Subject("DISMATH", "Discrete Mathematics", "Prof. Ionescu"));
            System.out.println(">> Default subjects added.");
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu(role);
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> showSubjects(repo);
                case "2" -> showThreadsForSubject(repo, scanner);
                case "3" -> {
                    if (role == UserRole.STUDENT) {
                        createThread(repo, scanner);
                    } else {
                        replyToThreadAsProfessor(repo, scanner);
                    }
                }
                case "0" -> {
                    running = false;
                    try {
                        storage.saveData(repo);
                        System.out.println(">> Data saved successfully.");
                    } catch (IOException e) {
                        System.out.println("Could not save data: " + e.getMessage());
                        System.out.println(">> Changes may be lost!");
                    }
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Goodbye!");
    }

    private static UserRole parseUserRole(String[] args) {
        if (args == null || args.length == 0) {
            System.out.println("No role provided. Defaulting to STUDENT.");
            return UserRole.STUDENT;
        }

        String arg = args[0].trim().toUpperCase();
        return switch (arg) {
            case "PROFESSOR" -> UserRole.PROFESSOR;
            case "STUDENT" -> UserRole.STUDENT;
            default -> {
                System.out.println("Unknown role '" + arg + "'. Defaulting to STUDENT.");
                yield UserRole.STUDENT;
            }
        };
    }

    private static void printMenu(UserRole role) {
        System.out.println();
        System.out.println("=== Student Forum ===");
        System.out.println("Logged in as: " + role);
        System.out.println("1. View subjects");
        System.out.println("2. View threads for a subject");

        if (role == UserRole.STUDENT) {
            System.out.println("3. Create new question (thread)");
        } else {
            System.out.println("3. Reply to a thread");
        }

        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void showSubjects(ForumRepository repo) {
        List<Subject> subjects = repo.getAllSubjects();
        if (subjects.isEmpty()) {
            System.out.println("No subjects.");
        } else {
            for (Subject s : subjects) {
                System.out.println(" - " + s.toPrettyString());
            }
        }
    }

    private static void showThreadsForSubject(ForumRepository repo, Scanner scanner) {
        System.out.println("Available subjects:");
        for (Subject s : repo.getAllSubjects()) {
            System.out.println(" - " + s.toPrettyString());
        }

        System.out.print("Enter subject code: ");
        String code = scanner.nextLine();

        try {
            repo.getSubjectByCode(code);
            List<Question> threads = repo.getThreadsForSubject(code);

            if (threads.isEmpty()) {
                System.out.println("No threads for this subject yet.");
            } else {
                for (Question t : threads) {
                    System.out.println(t.toPrettyString());
                }
            }

        } catch (SubjectNotFound e) {
            System.out.println(e.getMessage());
            System.out.println(">> Returning to menu so you can choose again.");
        }
    }

    private static void createThread(ForumRepository repo, Scanner scanner) {
        try {
            System.out.println("Available subjects:");
            for (Subject s : repo.getAllSubjects()) {
                System.out.println(" - " + s.toPrettyString());
            }

            System.out.print("Enter subject code: ");
            String subjectCode = scanner.nextLine();
            InputValidator.requireNonEmpty(subjectCode, "Subject code");

            System.out.print("Enter question title: ");
            String title = scanner.nextLine();
            InputValidator.requireNonEmpty(title, "Title");
            InputValidator.requireLengthBetween(title, "Title", 5, 100);

            System.out.print("Enter question content: ");
            String content = scanner.nextLine();
            InputValidator.requireNonEmpty(content, "Content");

            Question t = repo.createThread(subjectCode, title, content);
            System.out.println(">> Thread created successfully with id " + t.getId());

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
            System.out.println(">> Please re-enter the data correctly.");

        } catch (SubjectNotFound e) {
            System.out.println(e.getMessage());
            System.out.println(">> Thread was NOT created. Returning to menu.");
        }
    }

    private static void replyToThreadAsProfessor(ForumRepository repo, Scanner scanner) {
        try {
            System.out.print("Enter thread id: ");
            String idStr = scanner.nextLine();
            long id = Long.parseLong(idStr);

            System.out.print("Enter reply content: ");
            String content = scanner.nextLine();
            InputValidator.requireNonEmpty(content, "Content");

            repo.replyToThread(id, "PROFESSOR", content);
            System.out.println(">> Reply added successfully.");

        } catch (NumberFormatException e) {
            System.out.println("Thread id must be a number.");
            System.out.println(">> Returning to menu.");

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
            System.out.println(">> Reply not sent.");

        } catch (ThreadNotFound e) {
            System.out.println(e.getMessage());
            System.out.println(">> No reply was added.");
        }
    }
}
