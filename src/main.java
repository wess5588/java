import model.Student;
import repository.StudentRepository;
import util.StudentNotFoundException;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        StudentRepository repo = new StudentRepository();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("--- Student Management System ---");

        while (running) {
            System.out.println("\n1. Add Student | 2. Find Student | 3. List All | 4. Save & Exit");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter ID: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Name: ");
                    String name = scanner.nextLine();
                    repo.add(new Student(id, name));
                    System.out.println("Student added.");
                    break;

                case "2":
                    System.out.print("Enter ID to search: ");
                    String searchId = scanner.nextLine();
                    try {
                        // This handles your custom exception!
                        Student s = repo.findById(searchId);
                        System.out.println("Found: " + s);
                    } catch (StudentNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "3":
                    repo.findAll().forEach(System.out::println);
                    break;

                case "4":
                    try {
                        repo.saveAllToDisk();
                        System.out.println("Data saved. Goodbye!");
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }
}