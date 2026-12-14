package com.gradingservice.exception;

public class GradeNotFoundException extends RuntimeException {

    public GradeNotFoundException(Long id) {
        super("No grade found with id " + id);
    }
}
