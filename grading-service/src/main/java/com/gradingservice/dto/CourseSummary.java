package com.gradingservice.dto;

// One row of the custom summary endpoint: grouped results for a single course
public record CourseSummary(
        Long courseId,
        String courseTitle,
        int totalGrades,
        double averageScore,
        double passRatePercent
) {
}
