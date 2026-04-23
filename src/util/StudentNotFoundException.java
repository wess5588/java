package util;

public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String id) {
        super("Error: Student with ID '" + id + "' was not found in the database.");
    }
}