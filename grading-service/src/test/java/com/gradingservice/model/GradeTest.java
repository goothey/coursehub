package com.gradingservice.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeTest {

    private Grade withScore(int score) {
        Grade grade = new Grade();
        grade.setScore(score);
        return grade;
    }

    @Test
    void letterGradeFollowsTheScoreBands() {
        assertEquals("A", withScore(90).getLetterGrade());
        assertEquals("B", withScore(80).getLetterGrade());
        assertEquals("C", withScore(70).getLetterGrade());
        assertEquals("D", withScore(60).getLetterGrade());
        assertEquals("F", withScore(59).getLetterGrade());
    }

    @Test
    void passingStartsAtSixty() {
        assertTrue(withScore(60).isPassing());
        assertFalse(withScore(59).isPassing());
    }
}
