package com.ousl.student_management.controller;

import com.ousl.student_management.entity.Student;
import com.ousl.student_management.dto.StudentRequest;
import org.mockito.ArgumentCaptor;
import com.ousl.student_management.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    private StudentRepository repository;
    private StudentController controller;
    private Student student;

    @BeforeEach
    void setUp() {

        repository = mock(StudentRepository.class);
        controller = new StudentController(repository);

        student = new Student(
                "Kamal Perera",
                "kamal@ousl.lk",
                "Cloud Computing"
        );

        student.setId(1L);
    }

    @Test
    void shouldCreateStudent() {

        StudentRequest input = new StudentRequest(
                "Kamal Perera",
                "kamal@ousl.lk",
                "Cloud Computing"
        );

        when(repository.save(any(Student.class))).thenReturn(student);

        Student result = controller.createStudent(input);

        assertEquals("Kamal Perera", result.getName());
        assertEquals(1L, result.getId());

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(captor.capture());
        Student saved = captor.getValue();
        assertNull(saved.getId());
        assertEquals(input.name(), saved.getName());
        assertEquals(input.email(), saved.getEmail());
        assertEquals(input.course(), saved.getCourse());
    }

    @Test
    void shouldGetAllStudents() {

        when(repository.findAll())
                .thenReturn(List.of(student));

        List<Student> result = controller.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Kamal Perera", result.get(0).getName());
    }

    @Test
    void shouldGetStudentById() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        var response = controller.getStudentById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(student, response.getBody());
    }

    @Test
    void shouldReturnNotFoundForMissingStudent() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        var response = controller.getStudentById(99L);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );
    }

    @Test
    void shouldUpdateStudent() {

        StudentRequest updated = new StudentRequest(
                "Kamal Perera",
                "kamal.updated@ousl.lk",
                "DevSecOps"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        when(repository.save(student))
                .thenReturn(student);

        var response = controller.updateStudent(1L, updated);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("DevSecOps", response.getBody().getCourse());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingStudent() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        var response = controller.updateStudent(99L, new StudentRequest(student.getName(), student.getEmail(), student.getCourse()));

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );

        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void shouldDeleteStudent() {

        when(repository.existsById(1L)).thenReturn(true);

        var response = controller.deleteStudent(1L);

        assertEquals(
                HttpStatus.NO_CONTENT,
                response.getStatusCode()
        );

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingStudent() {

        when(repository.existsById(99L)).thenReturn(false);

        var response = controller.deleteStudent(99L);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );

        verify(repository, never()).deleteById(anyLong());
    }
}
