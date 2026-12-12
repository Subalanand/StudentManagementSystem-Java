import java.io.IOException;
import java.util.List;

public interface RecordOperations {
    void addStudent(Student student)
            throws DuplicateStudentException, IOException;

    Student searchStudent(String rollNumber)
            throws StudentNotFoundException;

    void updateStudent(String rollNumber, Student student)
            throws StudentNotFoundException, DuplicateStudentException, IOException;

    boolean deleteStudent(String rollNumber)
            throws StudentNotFoundException, IOException;

    List<Student> getAllStudents();

    void saveToFile() throws IOException;

    void loadFromFile() throws IOException, ClassNotFoundException;
}
