package com.coursehub.dto;

// One row returned by the Grading Service's GET /api/grades/summary
public record CourseGradeSummary(
        Long courseId,
        String courseTitle,
        int totalGrades,
        double averageScore,
        double passRatePercent
) {
}
