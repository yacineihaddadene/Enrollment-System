package com.champlain.enrollmentsservice.businesslayer.enrollments;

import com.champlain.enrollmentsservice.TestData;
import com.champlain.enrollmentsservice.dataaccesslayer.Enrollment;
import com.champlain.enrollmentsservice.dataaccesslayer.EnrollmentRepository;
import com.champlain.enrollmentsservice.domainclientlayer.courses.CourseServiceClient;
import com.champlain.enrollmentsservice.domainclientlayer.students.StudentServiceClientAsynchronous;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentRequestModel;
import com.champlain.enrollmentsservice.presentationlayer.enrollments.EnrollmentResponseModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceUnitTest {

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentServiceClientAsynchronous studentClient;

    @Mock
    private CourseServiceClient courseClient;

    protected final TestData testData = new TestData();

    @Test
    void whenGetAllEnrollments_thenReturnAllEnrollments() {
        when(enrollmentRepository.findAll())
                .thenReturn(Flux.just(testData.enrollment1, testData.enrollment2));

        StepVerifier.create(enrollmentService.getAllEnrollments())
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void whenAddEnrollment_withValidRequestBody_ReturnEnrollmentResponseModel() {
        EnrollmentRequestModel req = testData.enrollment1RequestModel;

        when(studentClient.getStudentByStudentId(req.studentId()))
                .thenReturn(Mono.just(testData.student1ResponseModel));
        when(courseClient.getCourseByCourseId(req.courseId()))
                .thenReturn(Mono.just(testData.course1ResponseModel));

        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0, Enrollment.class)));

        StepVerifier.create(enrollmentService.addEnrollment(Mono.just(req)))
                .assertNext(resp -> {
                    assertThat(resp).isNotNull();
                    assertThat(resp.enrollmentYear()).isEqualTo(req.enrollmentYear());
                    assertThat(resp.semester()).isEqualTo(req.semester());
                    assertThat(resp.studentId()).isEqualTo(req.studentId());
                    assertThat(resp.studentFirstName()).isEqualTo(testData.student1ResponseModel.firstName());
                    assertThat(resp.studentLastName()).isEqualTo(testData.student1ResponseModel.lastName());
                    assertThat(resp.courseId()).isEqualTo(req.courseId());
                    assertThat(resp.courseName()).isEqualTo(testData.course1ResponseModel.courseName());
                    assertThat(resp.courseNumber()).isEqualTo(testData.course1ResponseModel.courseNumber());
                })
                .verifyComplete();
    }
    @Test
    void whenAddEnrollment_repositorySaveErrors_thenServiceEmitsError() {
        EnrollmentRequestModel req = testData.enrollment1RequestModel;

        when(studentClient.getStudentByStudentId(req.studentId()))
                .thenReturn(Mono.just(testData.student1ResponseModel));
        when(courseClient.getCourseByCourseId(req.courseId()))
                .thenReturn(Mono.just(testData.course1ResponseModel));
        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenReturn(Mono.error(new RuntimeException("db write failed")));

        StepVerifier.create(enrollmentService.addEnrollment(Mono.just(req)))
                .expectErrorMatches(ex -> ex.getMessage() != null && ex.getMessage().contains("db write"))
                .verify();
    }



@Test
    void whenDeleteEnrollmentById_thenDeleteEnrollmentAndReturnEnrollmentResponseModel() {
        when(enrollmentRepository.findEnrollmentByEnrollmentId(testData.enrollment1.getEnrollmentId()))
                .thenReturn(Mono.just(testData.enrollment1));
        when(enrollmentRepository.delete(testData.enrollment1))
                .thenReturn(Mono.empty());

        StepVerifier.create(enrollmentService.deleteEnrollmentByEnrollmentId(testData.enrollment1.getEnrollmentId()))
                .assertNext(resp -> assertThat(resp.enrollmentId()).isEqualTo(testData.enrollment1.getEnrollmentId()))
                .verifyComplete();
    }


    @Test
    void whenAddEnrollment_studentClientErrors_thenServiceEmitsError() {
        EnrollmentRequestModel req = testData.enrollment1RequestModel;

        when(studentClient.getStudentByStudentId(req.studentId()))
                .thenReturn(Mono.error(new RuntimeException("student service down")));

        StepVerifier.create(enrollmentService.addEnrollment(Mono.just(req)))
                .expectErrorMatches(ex -> ex.getMessage() != null && ex.getMessage().toLowerCase().contains("student"))
                .verify();
    }

    @Test
    void whenAddEnrollment_courseClientErrors_thenServiceEmitsError() {
        EnrollmentRequestModel req = testData.enrollment1RequestModel;

        when(studentClient.getStudentByStudentId(req.studentId()))
                .thenReturn(Mono.just(testData.student1ResponseModel));
        when(courseClient.getCourseByCourseId(req.courseId()))
                .thenReturn(Mono.error(new RuntimeException("course service down")));

        StepVerifier.create(enrollmentService.addEnrollment(Mono.just(req)))
                .expectErrorMatches(ex -> ex.getMessage() != null && ex.getMessage().toLowerCase().contains("course"))
                .verify();
    }

}