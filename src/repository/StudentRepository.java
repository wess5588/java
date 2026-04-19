package repository;

import model.Student;
import util.DataFileHandler;
import util.StudentNotFoundException; // Import your new exception
import java.io.IOException;
import java.util.*;

public class StudentRepository implements IGenericRepository<Student, String> {
    private final Map<String, Student> studentMap = new HashMap<>();
    private final DataFileHandler fileHandler = new DataFileHandler();

    @Override
    public void add(Student student) {
        studentMap.put(student.getId(), student);
    }

    @Override
    public void remove(String id) {
        studentMap.remove(id);
    }

    // Now throws the custom exception instead of returning Optional
    @Override
    public Student findById(String id) throws StudentNotFoundException {
        if (!studentMap.containsKey(id)) {
            throw new StudentNotFoundException(id); // Triggering the custom exception
        }
        return studentMap.get(id);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(studentMap.values());
    }

    public void saveAllToDisk() throws IOException {
        fileHandler.saveToCSV(findAll());
    }
}