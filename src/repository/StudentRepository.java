package repository;

import model.Student;
import util.DataFileHandler;
import util.StudentNotFoundException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudentRepository implements IGenericRepository<Student, String> {
    private final Map<String, Student> studentMap = new HashMap<>();
    private final DataFileHandler fileHandler = new DataFileHandler();

    public StudentRepository() {
        try {
            loadAllFromDisk();
        } catch (IOException e) {
            System.out.println("Could not load saved students: " + e.getMessage());
        }
    }

    @Override
    public void add(Student student) {
        studentMap.put(normalizeId(student.getId()), student);
    }

    @Override
    public void remove(String id) {
        studentMap.remove(normalizeId(id));
    }

    @Override
    public Student findById(String id) throws StudentNotFoundException {
        String normalizedId = normalizeId(id);

        if (!studentMap.containsKey(normalizedId)) {
            throw new StudentNotFoundException(id);
        }

        return studentMap.get(normalizedId);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(studentMap.values());
    }

    public boolean existsById(String id) {
        return studentMap.containsKey(normalizeId(id));
    }

    public void saveAllToDisk() throws IOException {
        fileHandler.saveToCSV(findAll());
    }

    public void loadAllFromDisk() throws IOException {
        studentMap.clear();

        for (Student student : fileHandler.loadFromCSV()) {
            add(student);
        }
    }

    private String normalizeId(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }
}
