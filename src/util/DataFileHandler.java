package util;

import model.Student;
import model.SubjectGrade;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class DataFileHandler {
    private static final String FILE_NAME = "students.csv";
    private static final Pattern SUBJECT_PATTERN = Pattern.compile("(.+):([0-9]+(?:\\.[0-9]+)?)\\(coef ([0-9]+(?:\\.[0-9]+)?)\\)");

    public void saveToCSV(List<Student> students) throws IOException {
        Path targetPath = Path.of(FILE_NAME);
        Path tempPath = Path.of(FILE_NAME + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(tempPath)) {
            for (Student s : students) {
                String subjects = s.getSubjectGrades().stream()
                        .map(this::formatSubjectGrade)
                        .collect(Collectors.joining("; "));
                String line = String.format("%s,%s,%s,%.2f", s.getId(), s.getName(), subjects, s.getAverage());
                writer.write(line);
                writer.newLine();
            }
        }

        try {
            Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(tempPath);
            throw new IOException("students.csv is open in another program. Close it and try saving again.", e);
        }
    }

    public List<Student> loadFromCSV() throws IOException {
        List<Student> students = new ArrayList<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return students;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                Student student = parseStudent(line);

                if (student != null) {
                    students.add(student);
                }
            }
        }

        return students;
    }

    private Student parseStudent(String line) {
        String[] parts = line.split(",", 4);

        if (parts.length < 3) {
            return null;
        }

        Student student = new Student(parts[0].trim(), parts[1].trim());
        String subjects = parts[2].trim();

        if (!subjects.isEmpty()) {
            String[] subjectParts = subjects.split("; ");

            for (String subjectPart : subjectParts) {
                Matcher matcher = SUBJECT_PATTERN.matcher(subjectPart.trim());

                if (matcher.matches()) {
                    String subjectName = matcher.group(1).trim();
                    double grade = Double.parseDouble(matcher.group(2));
                    double coefficient = Double.parseDouble(matcher.group(3));
                    student.addSubjectGrade(subjectName, grade, coefficient);
                }
            }
        }

        return student;
    }

    private String formatSubjectGrade(SubjectGrade subjectGrade) {
        return String.format("%s:%.2f(coef %.2f)",
                subjectGrade.getSubjectName(),
                subjectGrade.getGrade(),
                subjectGrade.getCoefficient());
    }
}
