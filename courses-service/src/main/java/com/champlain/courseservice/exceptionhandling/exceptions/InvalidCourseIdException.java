package com.champlain.courseservice.exceptionhandling.exceptions;

public class InvalidCourseIdException extends RuntimeException {

    private static final String MESSAGE = "Course id=%s is invalid";


    public InvalidCourseIdException(String courseId) { super(MESSAGE.formatted(courseId)); }



}
