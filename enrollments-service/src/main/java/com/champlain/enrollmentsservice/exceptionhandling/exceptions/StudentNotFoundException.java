package com.champlain.enrollmentsservice.exceptionhandling.exceptions;

public class StudentNotFoundException extends RuntimeException{

    private static final String MESSAGE = "Student with id=%s is not found";


    public StudentNotFoundException(String courseId) { super(MESSAGE.formatted(courseId)); }


}
