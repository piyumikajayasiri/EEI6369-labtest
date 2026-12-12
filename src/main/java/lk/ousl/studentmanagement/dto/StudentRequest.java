package lk.ousl.studentmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be 100 characters or fewer")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 150, message = "Email must be 150 characters or fewer")
        String email,
        @NotBlank(message = "Course is required")
        @Size(max = 120, message = "Course must be 120 characters or fewer")
        String course,
        @NotNull(message = "Year of study is required")
        @Min(value = 1, message = "Year of study must be at least 1")
        @Max(value = 8, message = "Year of study cannot be greater than 8")
        Integer yearOfStudy) {
}
