package model;

public class SubjectGrade {
    private String subjectName;
    private double grade;
    private double coefficient;

    public SubjectGrade(String subjectName, double grade, double coefficient) {
        this.subjectName = subjectName;
        this.grade = grade;
        this.coefficient = coefficient;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public double getGrade() {
        return grade;
    }

    public double getCoefficient() {
        return coefficient;
    }

    @Override
    public String toString() {
        return subjectName + "[grade=" + grade + ", coefficient=" + coefficient + "]";
    }
}
