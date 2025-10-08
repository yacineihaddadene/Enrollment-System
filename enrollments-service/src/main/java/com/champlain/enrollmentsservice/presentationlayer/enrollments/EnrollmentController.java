package com.champlain.enrollmentsservice.presentationlayer.enrollments;

import com.champlain.enrollmentsservice.businesslayer.enrollments.EnrollmentService;
import com.champlain.enrollmentsservice.exceptionhandling.ApplicationExceptions;
import com.champlain.enrollmentsservice.validation.RequestValidation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.champlain.enrollmentsservice.validation.RequestValidation.requireValidCourseId;
import static com.champlain.enrollmentsservice.validation.RequestValidation.requireValidEnrollmentId;
import static com.champlain.enrollmentsservice.validation.RequestValidation.requireValidStudentId;

@RestController
@RequestMapping("/api/v1/enrollments")
@Slf4j
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping(value = "", produces = {MediaType.TEXT_EVENT_STREAM_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public Flux<EnrollmentResponseModel> getAllEnrollments() {
        return enrollmentService.getAllEnrollments();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<EnrollmentResponseModel>> addEnrollment(
            @RequestBody Mono<EnrollmentRequestModel> body) {

        return RequestValidation.validateBody()
                .apply(body)
                .flatMap(req -> {
                    if (req.studentId() == null) return ApplicationExceptions.missingStudentId();
                    if (req.courseId() == null)  return ApplicationExceptions.missingCourseId();

                    requireValidStudentId(req.studentId());
                    requireValidCourseId(req.courseId());

                    return enrollmentService.addEnrollment(Mono.just(req));
                })
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }

    @PutMapping(value = "/{enrollmentId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<EnrollmentResponseModel>> updateEnrollmentByEnrollmentId(
            @PathVariable String enrollmentId,
            @RequestBody Mono<EnrollmentRequestModel> body) {

        final String validEnrollmentId = requireValidEnrollmentId(enrollmentId);

        return RequestValidation.validateBody()
                .apply(body)
                .flatMap(req -> {
                    if (req.studentId() == null) return ApplicationExceptions.missingStudentId();
                    if (req.courseId() == null)  return ApplicationExceptions.missingCourseId();

                    requireValidStudentId(req.studentId());
                    requireValidCourseId(req.courseId());

                    return enrollmentService.updateEnrollmentByEnrollmentId(Mono.just(req), validEnrollmentId);
                })
                .map(ResponseEntity::ok);
    }

    @GetMapping(value = "/{enrollmentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<EnrollmentResponseModel>> getEnrollmentByEnrollmentId(@PathVariable String enrollmentId) {
        final String validEnrollmentId = requireValidEnrollmentId(enrollmentId);
        return enrollmentService.getEnrollmentByEnrollmentId(validEnrollmentId).map(ResponseEntity::ok);
    }

    @DeleteMapping(value = "/{enrollmentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<EnrollmentResponseModel>> deleteEnrollmentByEnrollmentId(@PathVariable String enrollmentId) {
        final String validEnrollmentId = requireValidEnrollmentId(enrollmentId);
        return enrollmentService.deleteEnrollmentByEnrollmentId(validEnrollmentId).map(ResponseEntity::ok);
    }
}
