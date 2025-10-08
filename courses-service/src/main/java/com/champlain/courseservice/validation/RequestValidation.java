package com.champlain.courseservice.validation;


import com.champlain.courseservice.exceptionhandling.ApplicationExceptions;
import com.champlain.courseservice.exceptionhandling.exceptions.InvalidInputException;
import com.champlain.courseservice.presentationlayer.CourseRequestModel;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public final class RequestValidation {

    public static UnaryOperator<Mono<CourseRequestModel>> validateBody(){
        return courseRequestModel -> courseRequestModel
                .filter(hasCourseNumber())
                .switchIfEmpty(ApplicationExceptions.missingCourseNumber())
                .filter(hasCourseName())
                .switchIfEmpty(ApplicationExceptions.missingCourseName())
                .filter(hasValidCredits())
                .switchIfEmpty(ApplicationExceptions.invalidCourseHours())
                .filter(hasValidHours())
                .switchIfEmpty(ApplicationExceptions.invalidCourseHours());
    }

    private static Predicate<CourseRequestModel> hasCourseNumber(){
        return courseRequestModel -> Objects.nonNull(courseRequestModel.courseNumber());
    }

    private static Predicate<CourseRequestModel> hasCourseName(){
        return courseRequestModel -> Objects.nonNull(courseRequestModel.courseName());
    }

    private static Predicate<CourseRequestModel> hasValidCredits(){
        return courseRequestModel -> Objects.nonNull(courseRequestModel.numCredits());
    }

    private static Predicate<CourseRequestModel> hasValidHours(){
        return courseRequestModel -> Objects.nonNull(courseRequestModel.numHours())
                && (courseRequestModel.numHours()>0);
    }
}
