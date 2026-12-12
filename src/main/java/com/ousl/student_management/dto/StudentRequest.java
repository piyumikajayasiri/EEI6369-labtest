package com.ousl.student_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "Student name is required") @Size(max = 255) String name,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email address") @Size(max = 255) String email,
        @NotBlank(message = "Course is required") @Size(max = 255) String course
) {}
