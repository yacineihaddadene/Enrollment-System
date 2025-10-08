package com.champlain.enrollmentsservice.exceptionhandling.exceptions;

public class InvalidEnrollmentIdException extends InvalidInputException {
    private static final String MESSAGE = "enrollment id is invalid: %s";
    public InvalidEnrollmentIdException(String enrollmentId) { super(MESSAGE.formatted(enrollmentId)); }
}
