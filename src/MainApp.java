import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static final long BACKUP_INTERVAL_MILLIS = 60_000L;

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();

        try {
            manager.loadFromFile();
            System.out.println("Existing student records loaded successfully.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load existing records: " + e.getMessage());
        }

        AutoBackupThread autoBackupThread =
                new AutoBackupThread(manager, BACKUP_INTERVAL_MILLIS);
        autoBackupThread.start();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        try {
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        addStudent(scanner, manager);
                        break;
                    case "2":
                        searchStudent(scanner, manager);
                        break;
                    case "3":
                        updateStudent(scanner, manager);
                        break;
                    case "4":
                        deleteStudent(scanner, manager);
                        break;
                    case "5":
                        displayAllStudents(manager);
                        break;
                    case "6":
                        try {
                            manager.saveToFile();
                            System.out.println("Records saved successfully.");
                        } catch (IOException e) {
                            System.out.println("Save failed: " + e.getMessage());
                        }
                        break;
                    case "7":
                        try {
                            manager.loadFromFile();
                            System.out.println("Records loaded successfully.");
                        } catch (IOException | ClassNotFoundException e) {
                            System.out.println("Load failed: " + e.getMessage());
                        }
                        break;
                    case "8":
                        try {
                            manager.backup();
                            System.out.println("Backup created successfully.");
                        } catch (IOException e) {
                            System.out.println("Backup failed: " + e.getMessage());
                        }
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } finally {
            autoBackupThread.stopBackup();
            scanner.close();
            try {
                manager.saveToFile();
                System.out.println("Records saved before exit.");
            } catch (IOException e) {
                System.out.println("Could not save records: " + e.getMessage());
            }
            System.out.println("Goodbye!");
        }
    }

    private static void printMenu() {
        System.out.println("\n===== Student Management System =====");
        System.out.println("1. Add Student");
        System.out.println("2. Search Student");
        System.out.println("3. Update Student");
        System.out.println("4. Delete Student");
        System.out.println("5. Display All Students");
        System.out.println("6. Save Records");
        System.out.println("7. Load Records");
        System.out.println("8. Create Backup");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addStudent(Scanner scanner, StudentManager manager) {
        try {
            Student student = readStudent(scanner);
            manager.addStudent(student);
            System.out.println("Student added successfully.");
        } catch (DuplicateStudentException | IOException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchStudent(Scanner scanner, StudentManager manager) {
        try {
            System.out.print("Enter roll number: ");
            Student student = manager.searchStudent(scanner.nextLine());
            System.out.println(student);
        } catch (StudentNotFoundException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updateStudent(Scanner scanner, StudentManager manager) {
        try {
            System.out.print("Enter roll number to update: ");
            String rollNumber = scanner.nextLine();
            manager.searchStudent(rollNumber);
            Student updatedStudent = readStudent(scanner);
            manager.updateStudent(rollNumber, updatedStudent);
            System.out.println("Student updated successfully.");
        } catch (StudentNotFoundException | DuplicateStudentException | IOException
                | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteStudent(Scanner scanner, StudentManager manager) {
        try {
            System.out.print("Enter roll number: ");
            String rollNumber = scanner.nextLine();
            manager.deleteStudent(rollNumber);
            System.out.println("Student deleted successfully.");
        } catch (StudentNotFoundException | IOException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayAllStudents(StudentManager manager) {
        List<Student> students = manager.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        System.out.println("\n----- Student Records -----");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static Student readStudent(Scanner scanner) {
        System.out.print("Roll Number: ");
        String rollNumber = scanner.nextLine();
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = readInt(scanner);
        System.out.print("Course: ");
        String course = scanner.nextLine();
        System.out.print("Marks: ");
        double marks = readDouble(scanner);
        return new Student(rollNumber, name, age, course, marks);
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid whole number: ");
            }
        }
    }

    private static double readDouble(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}
