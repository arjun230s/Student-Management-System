// Student.java
// Blueprint for a Student object — uses Encapsulation (private fields + getters/setters)

public class Student {
    private int id;
    private String name;
    private String branch;
    private double cgpa;

    public Student(int id, String name, String branch, double cgpa) {
        this.id = id;
        this.name = name;
        this.branch = branch;
        this.cgpa = cgpa;
    }

    // Getters
    public int getId()        { return id; }
    public String getName()   { return name; }
    public String getBranch() { return branch; }
    public double getCgpa()   { return cgpa; }

    // Setters
    public void setCgpa(double cgpa)     { this.cgpa = cgpa; }
    public void setName(String name)     { this.name = name; }
    public void setBranch(String branch) { this.branch = branch; }

    // Convert to JSON string manually — no external libraries needed
    public String toJson() {
        return "{\"id\":" + id +
               ",\"name\":\"" + name + "\"" +
               ",\"branch\":\"" + branch + "\"" +
               ",\"cgpa\":" + cgpa + "}";
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Branch: " + branch + " | CGPA: " + cgpa;
    }
}
