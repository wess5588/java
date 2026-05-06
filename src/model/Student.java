package model;

import java.util.ArrayList;
import java.util.List;

public class Student {
    private String id;
    private String name;
    private List<SubjectGrade> subjectGrades;

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.subjectGrades = new ArrayList<>();
    }

    public void addSubjectGrade(String subjectName, double grade, double coefficient) {
        this.subjectGrades.add(new SubjectGrade(subjectName, grade, coefficient));
    }

    public double getAverage() {
        double totalCoefficients = subjectGrades.stream()
                .mapToDouble(SubjectGrade::getCoefficient)
                .sum();

        if (totalCoefficients == 0.0) {
            return 0.0;
        }

        double weightedSum = subjectGrades.stream()
                .mapToDouble(subjectGrade -> subjectGrade.getGrade() * subjectGrade.getCoefficient())
                .sum();

        return weightedSum / totalCoefficients;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<SubjectGrade> getSubjectGrades() {
        return subjectGrades;
    }

    @Override
    public String toString() {
        return "Student[ID=" + id + ", Name=" + name + ", Subjects=" + subjectGrades + ", Avg=" + String.format("%.2f", getAverage()) + "]";
    }
}
