package lk.ousl.studentmanagement.service;

public class DuplicateStudentEmailException extends RuntimeException {
    public DuplicateStudentEmailException(String email) {
        super("A student with email " + email + " already exists");
    }
}
