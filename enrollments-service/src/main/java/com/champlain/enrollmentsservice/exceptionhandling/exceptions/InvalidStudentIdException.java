package com.champlain.enrollmentsservice.exceptionhandling.exceptions;

public class InvalidStudentIdException extends InvalidInputException {
    private static final String MESSAGE = "student id is invalid: %s";
    public InvalidStudentIdException(String studentId) { super(MESSAGE.formatted(studentId)); }
}
