package lk.ousl.studentmanagement.service;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(Long id) {
        super("Student with ID " + id + " was not found");
    }
}
