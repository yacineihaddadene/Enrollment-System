package com.champlain.enrollmentsservice.mapper;


import com.champlain.enrollmentsservice.businesslayer.enrollments.RequestContext;
import com.champlain.enrollmentsservice.dataaccesslayer.Enrollment;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentResponseModel;

import java.util.UUID;

public class EntityModelMapper {

    public static Enrollment toEnrollmentEntity(RequestContext rc) {
        return Enrollment.builder()
                .enrollmentId(generateUUIDString())
                .enrollmentYear(rc.getEnrollmentRequestModel().enrollmentYear())
                .semester(rc.getEnrollmentRequestModel().semester())
                .studentId(rc.getStudentResponseModel().studentId())
                .studentFirstName(rc.getStudentResponseModel().firstName())
                .studentLastName(rc.getStudentResponseModel().lastName())
                .courseId(rc.getCourseResponseModel().courseId())
                .courseName(rc.getCourseResponseModel().courseName())
                .courseNumber(rc.getCourseResponseModel().courseNumber())
                .build();
    }

    public static String generateUUIDString() {
        return UUID.randomUUID().toString();
    }

    public static EnrollmentResponseModel toEnrollmentResponseModel(Enrollment e) {
        return new EnrollmentResponseModel(
                e.getEnrollmentId(),
                e.getEnrollmentYear(),
                e.getSemester(),
                e.getStudentId(),
                e.getStudentFirstName(),
                e.getStudentLastName(),
                e.getCourseId(),
                e.getCourseNumber(),
                e.getCourseName()
        );
    }
}
