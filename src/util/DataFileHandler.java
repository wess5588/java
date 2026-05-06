package util;

import model.Student;
import model.SubjectGrade;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataFileHandler {
    private static final String FILE_NAME = "students.csv";
    private static final String HEADER = "Student ID,Name,Subject,Grade,Coefficient";
    private static final Pattern SUBJECT_PATTERN = Pattern.compile("(.+):([0-9]+(?:\\.[0-9]+)?)\\(coef ([0-9]+(?:\\.[0-9]+)?)\\)");

    public void saveToCSV(List<Student> students) throws IOException {
        Path targetPath = Path.of(FILE_NAME);
        Path tempPath = Path.of(FILE_NAME + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(tempPath)) {
            writer.write(HEADER);
            writer.newLine();

            for (Student s : students) {
                for (SubjectGrade subjectGrade : s.getSubjectGrades()) {
                    writer.write(String.join(",",
                            escapeCsv(s.getId()),
                            escapeCsv(s.getName()),
                            escapeCsv(subjectGrade.getSubjectName()),
                            String.format("%.2f", subjectGrade.getGrade()),
                            String.format("%.2f", subjectGrade.getCoefficient())
                    ));
                    writer.newLine();
                }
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
        Map<String, Student> studentsById = new LinkedHashMap<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean headerChecked = false;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                if (!headerChecked && line.equals(HEADER)) {
                    headerChecked = true;
                    continue;
                }

                headerChecked = true;
                addParsedLine(studentsById, line);
            }
        }

        return new ArrayList<>(studentsById.values());
    }

    private void addParsedLine(Map<String, Student> studentsById, String line) {
        List<String> columns = parseCsvLine(line);

        if (columns.size() >= 5) {
            String id = columns.get(0).trim();
            String name = columns.get(1).trim();
            String subjectName = columns.get(2).trim();
            double grade = Double.parseDouble(columns.get(3).trim());
            double coefficient = Double.parseDouble(columns.get(4).trim());

            Student student = studentsById.computeIfAbsent(id, key -> new Student(id, name));
            student.addSubjectGrade(subjectName, grade, coefficient);
            return;
        }

        Student legacyStudent = parseLegacyStudent(line);

        if (legacyStudent != null) {
            studentsById.put(legacyStudent.getId(), legacyStudent);
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);

            if (currentChar == '"') {
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (currentChar == ',' && !insideQuotes) {
                columns.add(current.toString());
                current.setLength(0);
            } else {
                current.append(currentChar);
            }
        }

        columns.add(current.toString());
        return columns;
    }

    private Student parseLegacyStudent(String line) {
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

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
