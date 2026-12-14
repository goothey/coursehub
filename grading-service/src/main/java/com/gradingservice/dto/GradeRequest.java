package com.gradingservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The body CourseHub (or any client) sends when creating or updating a grade
public record GradeRequest(
        @NotBlank(message = "Student name is required")
        @Size(min = 2, max = 60, message = "Student name must be 2 to 60 characters")
        String studentName,

        @NotNull(message = "Course ID is required")
        Long courseId,

        @NotBlank(message = "Course title is required")
        @Size(max = 100, message = "Course title must be 100 characters or fewer")
        String courseTitle,

        @NotNull(message = "Score is required")
        @Min(value = 0, message = "Score cannot be below 0")
        @Max(value = 100, message = "Score cannot be above 100")
        Integer score,

        @NotBlank(message = "Semester is required")
        @Size(max = 30, message = "Semester must be 30 characters or fewer")
        String semester
) {
}
