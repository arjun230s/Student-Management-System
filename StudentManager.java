// StudentManager.java
// All business logic: add, delete, search, update, sort
// Uses ArrayList from Java Collections Framework

import java.util.ArrayList;
import java.util.Collections;

public class StudentManager {

    private ArrayList<Student> studentList = new ArrayList<>();

    // ── ADD ──────────────────────────────────────────
    public String addStudent(int id, String name, String branch, double cgpa) {
        for (Student s : studentList) {
            if (s.getId() == id) {
                return "ERROR: Student with ID " + id + " already exists.";
            }
        }
        studentList.add(new Student(id, name, branch, cgpa));
        return "SUCCESS: Student " + name + " added.";
    }

    // ── DELETE ───────────────────────────────────────
    public String deleteStudent(int id) {
        for (Student s : studentList) {
            if (s.getId() == id) {
                String name = s.getName();
                studentList.remove(s);
                return "SUCCESS: " + name + " deleted.";
            }
        }
        return "ERROR: No student found with ID " + id;
    }

    // ── UPDATE CGPA ──────────────────────────────────
    public String updateStudent(int id, String name, String branch, double cgpa) {
        for (Student s : studentList) {
            if (s.getId() == id) {
                s.setName(name);
                s.setBranch(branch);
                s.setCgpa(cgpa);
                return "SUCCESS: Student ID " + id + " updated.";
            }
        }
        return "ERROR: No student found with ID " + id;
    }

    // ── GET ALL as JSON array ────────────────────────
    public String getAllJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < studentList.size(); i++) {
            sb.append(studentList.get(i).toJson());
            if (i < studentList.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // ── SEARCH BY ID — returns JSON ──────────────────
    public String searchByIdJson(int id) {
        for (Student s : studentList) {
            if (s.getId() == id) return s.toJson();
        }
        return "null";
    }

    // ── SORT BY CGPA (highest first) ─────────────────
    public String sortByCgpaJson() {
        Collections.sort(studentList, (a, b) -> Double.compare(b.getCgpa(), a.getCgpa()));
        return getAllJson();
    }

    // ── SORT BY NAME (A-Z) ───────────────────────────
    public String sortByNameJson() {
        Collections.sort(studentList, (a, b) -> a.getName().compareTo(b.getName()));
        return getAllJson();
    }

    // ── COUNT ────────────────────────────────────────
    public int count() {
        return studentList.size();
    }
}
