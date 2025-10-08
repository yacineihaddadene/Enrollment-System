package com.champlain.enrollmentsservice.presentationlayer.enrollments;

import com.champlain.enrollmentsservice.TestData;
import com.champlain.enrollmentsservice.businesslayer.enrollments.EnrollmentService;
import com.champlain.enrollmentsservice.exceptionhandling.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentControllerUnitTest {

    @InjectMocks
    private EnrollmentController enrollmentController;

    @Mock
    private EnrollmentService enrollmentService;

    private final TestData testData = new TestData();

    @Test
    void whenGetEnrollmentByEnrollmentId_withNonExistingEnrollmentId_thenReturnEmptyMono() {
        when(enrollmentService.getEnrollmentByEnrollmentId(TestData.NON_EXISTING_ENROLLMENTID))
                .thenReturn(Mono.empty());

        Mono<ResponseEntity<EnrollmentResponseModel>> result =
                enrollmentController.getEnrollmentByEnrollmentId(TestData.NON_EXISTING_ENROLLMENTID);

        StepVerifier.create(result)
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    void whenGetEnrollmentByEnrollmentId_withExistingEnrollmentId_thenReturnEnrollmentResponseModel() {
        EnrollmentResponseModel resp = new EnrollmentResponseModel(
                testData.enrollment1.getEnrollmentId(),
                testData.enrollment1.getEnrollmentYear(),
                testData.enrollment1.getSemester(),
                testData.enrollment1.getStudentId(),
                testData.enrollment1.getStudentFirstName(),
                testData.enrollment1.getStudentLastName(),
                testData.enrollment1.getCourseId(),
                testData.enrollment1.getCourseName(),
                testData.enrollment1.getCourseNumber()
        );
        when(enrollmentService.getEnrollmentByEnrollmentId(resp.enrollmentId()))
                .thenReturn(Mono.just(resp));

        StepVerifier.create(enrollmentController.getEnrollmentByEnrollmentId(resp.enrollmentId()))
                .assertNext(re -> {
                    assertNotNull(re);
                    assertTrue(re.getStatusCode().is2xxSuccessful());
                    assertNotNull(re.getBody());
                    assertEquals(resp.enrollmentId(), re.getBody().enrollmentId());
                })
                .verifyComplete();
    }

    @Test
    void whenGetEnrollmentByEnrollmentId_withInvalidEnrollmentId_thenThrowInvalidInputExceptionSynchronously() {
        assertThrows(
                InvalidInputException.class,
                () -> enrollmentController.getEnrollmentByEnrollmentId(TestData.INVALID_ENROLLMENTID)
        );
    }

    @Test
    void getAllEnrollments_whenServiceReturnsEmpty_thenControllerReturnsEmptyFlux() {
        when(enrollmentService.getAllEnrollments()).thenReturn(Flux.empty());

        StepVerifier.create(enrollmentController.getAllEnrollments())
                .expectNextCount(0)
                .verifyComplete();
    }


}
