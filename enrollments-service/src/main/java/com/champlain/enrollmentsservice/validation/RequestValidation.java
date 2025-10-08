package com.champlain.enrollmentsservice.validation;

import com.champlain.enrollmentsservice.exceptionhandling.ApplicationExceptions;
import com.champlain.enrollmentsservice.exceptionhandling.exceptions.InvalidCourseIdException;
import com.champlain.enrollmentsservice.exceptionhandling.exceptions.InvalidEnrollmentIdException;
import com.champlain.enrollmentsservice.exceptionhandling.exceptions.InvalidStudentIdException;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentRequestModel;
import reactor.core.publisher.Mono;

import java.time.Year;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

public final class RequestValidation {

    private RequestValidation() { }

    // --- Simple UUID v4 (36 chars) check used for IDs ---
    private static final Pattern UUID36 = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );

    public static String requireValidEnrollmentId(String enrollmentId) {
        if (enrollmentId == null || !UUID36.matcher(enrollmentId).matches()) {
            throw new InvalidEnrollmentIdException(String.valueOf(enrollmentId));
        }
        return enrollmentId;
    }

    public static String requireValidStudentId(String studentId) {
        if (studentId == null || !UUID36.matcher(studentId).matches()) {
            throw new InvalidStudentIdException(String.valueOf(studentId));
        }
        return studentId;
    }

    public static String requireValidCourseId(String courseId) {
        if (courseId == null || !UUID36.matcher(courseId).matches()) {
            throw new InvalidCourseIdException(String.valueOf(courseId));
        }
        return courseId;
    }

    /**
     * Body-level validation for POST/PUT that is NOT about IDs.
     * (IDs are validated in the controller per your requirement.)
     */
    public static UnaryOperator<Mono<EnrollmentRequestModel>> validateBody() {
        return body -> body
                .filter(hasSemester())
                .switchIfEmpty(ApplicationExceptions.missingSemester())
                .filter(hasValidYear())
                .switchIfEmpty(ApplicationExceptions.invalidEnrollmentYear());
    }

    private static Predicate<EnrollmentRequestModel> hasSemester() {
        return req -> req.semester() != null;
    }

    private static Predicate<EnrollmentRequestModel> hasValidYear() {
        return req -> {
            Integer y = req.enrollmentYear();
            if (y == null) return false;
            int max = Year.now().plusYears(1).getValue();
            return y >= 2000 && y <= max;
        };
    }
}
