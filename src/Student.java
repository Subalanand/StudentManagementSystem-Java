public class Student extends Person {
    private static final long serialVersionUID = 1L;

    private String rollNumber;
    private String course;
    private double marks;

    public Student() {
    }

    public Student(String rollNumber, String name, int age, String course, double marks) {
        super(name, age);
        setRollNumber(rollNumber);
        setCourse(course);
        setMarks(marks);
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number cannot be empty.");
        }
        this.rollNumber = rollNumber.trim();
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Course cannot be empty.");
        }
        this.course = course.trim();
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    @Override
    public String toString() {
        return "Roll Number: " + rollNumber + ", " + super.toString()
                + ", Course: " + course + ", Marks: " + marks;
    }
}
