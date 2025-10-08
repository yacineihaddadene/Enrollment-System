package com.champlain.enrollmentsservice.businesslayer.enrollments;

import com.champlain.enrollmentsservice.dataaccesslayer.Enrollment;
import com.champlain.enrollmentsservice.dataaccesslayer.EnrollmentRepository;
import com.champlain.enrollmentsservice.domainclientlayer.courses.CourseServiceClient;
import com.champlain.enrollmentsservice.domainclientlayer.students.StudentServiceClientAsynchronous;
import com.champlain.enrollmentsservice.exceptionhandling.ApplicationExceptions;
import com.champlain.enrollmentsservice.mapper.EntityModelMapper;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentRequestModel;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentResponseModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    final private StudentServiceClientAsynchronous studentClient;
    final private CourseServiceClient courseClient;
    final private EnrollmentRepository enrollmentRepository;

    public EnrollmentServiceImpl(StudentServiceClientAsynchronous studentClient,
                                 CourseServiceClient courseClient,
                                 EnrollmentRepository enrollmentRepository) {
        this.studentClient = studentClient;
        this.courseClient = courseClient;
        this.enrollmentRepository = enrollmentRepository;
    }

    // POST
    @Override
    public Mono<EnrollmentResponseModel> addEnrollment(Mono<EnrollmentRequestModel> enrollmentRequestModel) {
        return enrollmentRequestModel
                .map(RequestContext::new)
                .flatMap(this::studentRequestResponse)
                .flatMap(this::courseRequestResponse)
                .map(EntityModelMapper::toEnrollmentEntity)
                .flatMap(enrollmentRepository::save)
                .map(EntityModelMapper::toEnrollmentResponseModel);
    }

    @Override
    public Flux<EnrollmentResponseModel> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .map(EntityModelMapper::toEnrollmentResponseModel);
    }

    @Override
    public Mono<EnrollmentResponseModel> getEnrollmentByEnrollmentId(String enrollmentId) {
        return enrollmentRepository.findEnrollmentByEnrollmentId(enrollmentId)
                .switchIfEmpty(ApplicationExceptions.enrollmentNotFound(enrollmentId))
                .map(EntityModelMapper::toEnrollmentResponseModel);
    }

    @Override
    public Mono<EnrollmentResponseModel> updateEnrollmentByEnrollmentId(Mono<EnrollmentRequestModel> enrollmentRequestModel,
                                                                        String enrollmentId) {
        return enrollmentRepository.findEnrollmentByEnrollmentId(enrollmentId)
                .switchIfEmpty(ApplicationExceptions.enrollmentNotFound(enrollmentId))
                .flatMap(existing ->
                        enrollmentRequestModel
                                .map(RequestContext::new)
                                .flatMap(this::studentRequestResponse)
                                .flatMap(this::courseRequestResponse)
                                .map(EntityModelMapper::toEnrollmentEntity)
                                .doOnNext(e -> e.setId(existing.getId()))
                                .doOnNext(e -> e.setEnrollmentId(existing.getEnrollmentId()))
                                .flatMap(enrollmentRepository::save)
                                .map(EntityModelMapper::toEnrollmentResponseModel)
                );
    }

    @Override
    public Mono<EnrollmentResponseModel> deleteEnrollmentByEnrollmentId(String enrollmentId) {
        return enrollmentRepository.findEnrollmentByEnrollmentId(enrollmentId)
                .switchIfEmpty(ApplicationExceptions.enrollmentNotFound(enrollmentId))
                .flatMap(existing -> enrollmentRepository.delete(existing).then(Mono.just(existing)))
                .map(EntityModelMapper::toEnrollmentResponseModel);
    }


    private Mono<RequestContext> studentRequestResponse(RequestContext rc) {
        return this.studentClient
                .getStudentByStudentId(rc.getEnrollmentRequestModel().studentId())
                .doOnNext(rc::setStudentResponseModel)
                .thenReturn(rc);
    }

    private Mono<RequestContext> courseRequestResponse(RequestContext rc) {
        return this.courseClient
                .getCourseByCourseId(rc.getEnrollmentRequestModel().courseId())
                .doOnNext(rc::setCourseResponseModel)
                .thenReturn(rc);
    }
}
