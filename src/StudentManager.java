import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StudentManager implements RecordOperations, Serializable {
    private static final long serialVersionUID = 1L;

    public static final String DEFAULT_DATA_FILE = "students.dat";
    public static final String DEFAULT_BACKUP_FILE = "students_backup.dat";

    private final List<Student> students = new ArrayList<Student>();

    @Override
    public synchronized void addStudent(Student student)
            throws DuplicateStudentException, IOException {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (findStudentIndex(student.getRollNumber()) >= 0) {
            throw new DuplicateStudentException(
                    "A student with roll number " + student.getRollNumber() + " already exists.");
        }
        students.add(student);
        saveToFile();
    }

    @Override
    public synchronized Student searchStudent(String rollNumber)
            throws StudentNotFoundException {
        int index = findStudentIndex(normalizeRollNumber(rollNumber));
        if (index < 0) {
            throw new StudentNotFoundException(
                    "Student with roll number " + rollNumber + " was not found.");
        }
        return students.get(index);
    }

    @Override
    public synchronized void updateStudent(String rollNumber, Student updatedStudent)
            throws StudentNotFoundException, DuplicateStudentException, IOException {
        rollNumber = normalizeRollNumber(rollNumber);
        int index = findStudentIndex(rollNumber);
        if (index < 0) {
            throw new StudentNotFoundException(
                    "Student with roll number " + rollNumber + " was not found.");
        }
        if (updatedStudent == null) {
            throw new IllegalArgumentException("Updated student cannot be null.");
        }

        int newRollIndex = findStudentIndex(updatedStudent.getRollNumber());
        if (newRollIndex >= 0 && newRollIndex != index) {
            throw new DuplicateStudentException(
                    "A student with roll number " + updatedStudent.getRollNumber() + " already exists.");
        }

        students.set(index, updatedStudent);
        saveToFile();
    }

    @Override
    public synchronized boolean deleteStudent(String rollNumber)
            throws StudentNotFoundException, IOException {
        int index = findStudentIndex(normalizeRollNumber(rollNumber));
        if (index < 0) {
            throw new StudentNotFoundException(
                    "Student with roll number " + rollNumber + " was not found.");
        }
        students.remove(index);
        saveToFile();
        return true;
    }

    @Override
    public synchronized List<Student> getAllStudents() {
        return new ArrayList<Student>(students);
    }

    @Override
    public synchronized void saveToFile() throws IOException {
        saveToFile(DEFAULT_DATA_FILE);
    }

    public synchronized void saveToFile(String fileName) throws IOException {
        File file = new File(fileName);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create backup directory: " + parent);
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            output.writeObject(students);
        }
    }

    @Override
    public synchronized void loadFromFile() throws IOException, ClassNotFoundException {
        loadFromFile(DEFAULT_DATA_FILE);
    }

    @SuppressWarnings("unchecked")
    public synchronized void loadFromFile(String fileName)
            throws IOException, ClassNotFoundException {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            Object data = input.readObject();
            if (!(data instanceof List<?>)) {
                throw new IOException("Invalid student data file.");
            }
            students.clear();
            for (Object item : (List<?>) data) {
                if (!(item instanceof Student)) {
                    throw new IOException("Data file contains an invalid record.");
                }
                students.add((Student) item);
            }
        }
    }

    public synchronized void backup() throws IOException {
        saveToFile(DEFAULT_BACKUP_FILE);
    }

    private int findStudentIndex(String rollNumber) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getRollNumber().equalsIgnoreCase(rollNumber)) {
                return i;
            }
        }
        return -1;
    }

    private String normalizeRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number cannot be empty.");
        }
        return rollNumber.trim();
    }
}
