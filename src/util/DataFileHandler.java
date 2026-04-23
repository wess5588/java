package util;

import model.Student;
import java.io.*;
import java.util.List;

public class DataFileHandler {
    private static final String FILE_NAME = "students.csv";

    // Saving students to CSV
    public void saveToCSV(List<Student> students) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Student s : students) {
                // Formatting: ID,Name,Avg
                String line = String.format("%s,%s,%.2f", s.getId(), s.getName(), s.getAverage());
                writer.write(line);
                writer.newLine();
            }
        }
    }
}