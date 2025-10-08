package com.champlain.enrollmentsservice.exceptionhandling.exceptions;

public class EnrollmentNotFoundException extends RuntimeException{

    private static final String MESSAGE = "Enrollment with id=%s is not found";


    public EnrollmentNotFoundException(String courseId) { super(MESSAGE.formatted(courseId)); }


}
