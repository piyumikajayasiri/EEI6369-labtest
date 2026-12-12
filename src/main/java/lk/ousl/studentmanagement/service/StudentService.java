package lk.ousl.studentmanagement.service;

import java.util.List;

import lk.ousl.studentmanagement.dto.StudentRequest;
import lk.ousl.studentmanagement.dto.StudentResponse;
import lk.ousl.studentmanagement.entity.Student;
import lk.ousl.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    public StudentResponse create(StudentRequest request) {
        ensureEmailIsAvailable(request.email(), null);
        Student student = new Student(request.name(), request.email(), request.course(), request.yearOfStudy());
        return toResponse(repository.save(student));
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findEntityById(id);
        ensureEmailIsAvailable(request.email(), id);
        student.setName(request.name());
        student.setEmail(request.email());
        student.setCourse(request.course());
        student.setYearOfStudy(request.yearOfStudy());
        return toResponse(repository.save(student));
    }

    public void delete(Long id) {
        repository.delete(findEntityById(id));
    }

    private Student findEntityById(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailIsAvailable(String email, Long currentStudentId) {
        boolean exists = currentStudentId == null
                ? repository.existsByEmailIgnoreCase(email)
                : repository.existsByEmailIgnoreCaseAndIdNot(email, currentStudentId);
        if (exists) throw new DuplicateStudentEmailException(email);
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(),
                student.getCourse(), student.getYearOfStudy());
    }
}
