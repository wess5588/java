package model;

import java.util.ArrayList;
import java.util.List;

public class Student {
    private String id;
    private String name;
    private List<Double> grades;

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public void addGrade(double grade) {
        this.grades.add(grade);
    }

    public double getAverage() {
        return grades.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    // --- Getters and toString ---

    public String getId() {
        return id;
    }

    /**
     * Added this getter to fix the "cannot find symbol"
     * error in DataFileHandler.java
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Student[ID=" + id + ", Name=" + name + ", Avg=" + String.format("%.2f", getAverage()) + "]";
    }
}