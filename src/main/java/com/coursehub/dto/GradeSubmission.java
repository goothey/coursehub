package com.coursehub.dto;

// Sent from CourseHub to the Grading Service (POST /api/grades)
public record GradeSubmission(
        String studentName,
        Long courseId,
        String courseTitle,
        Integer score,
        String semester
) {
}
