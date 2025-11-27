package forum.model;

public class Subject implements Printable {

    private final String code;
    private final String name;
    private final String professorName;

    public Subject(String code, String name, String professorName) {
        this.code = code;
        this.name = name;
        this.professorName = professorName;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getProfessorName() {
        return professorName;
    }

    @Override
    public String toPrettyString() {
        return code + " - " + name + " (prof: " + professorName + ")";
    }

    @Override
    public String toString() {
        return toPrettyString();
    }
}
