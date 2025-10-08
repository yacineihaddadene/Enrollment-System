package com.champlain.enrollmentsservice.exceptionhandling.exceptions;

public class InvalidCourseIdException extends InvalidInputException {
    private static final String MESSAGE = "course id is invalid: %s";
    public InvalidCourseIdException(String courseId) { super(MESSAGE.formatted(courseId)); }
}
