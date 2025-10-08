package com.champlain.enrollmentsservice.presentationlayer.enrollments;

import com.champlain.enrollmentsservice.TestData;
import com.champlain.enrollmentsservice.dataaccesslayer.EnrollmentRepository;
import com.champlain.enrollmentsservice.domainclientlayer.courses.CourseResponseModel;
import com.champlain.enrollmentsservice.domainclientlayer.students.StudentResponseModel;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EnrollmentControllerIntegrationTest extends AbstractIntegrationClass {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    protected WebTestClient webTestClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void resetDb() {
        enrollmentRepository.deleteAll().block();
        enrollmentRepository.saveAll(reactor.core.publisher.Flux.just(testData.enrollment1, testData.enrollment2))
                .blockLast();
    }

    private void mockGetCourseByCourseIdSuccess(CourseResponseModel model) throws JsonProcessingException {
        String jsonBody = objectMapper.writeValueAsString(model);
        mockServerClient.when(HttpRequest.request("/api/v1/courses/" + model.courseId()))
                .respond(HttpResponse.response(jsonBody)
                        .withStatusCode(200)
                        .withContentType(org.mockserver.model.MediaType.APPLICATION_JSON));
    }
    private void mockGetCourseByCourseIdException(String courseId, int responseCode) {
        mockServerClient.when(HttpRequest.request("/api/v1/courses/" + courseId))
                .respond(HttpResponse.response()
                        .withStatusCode(responseCode)
                        .withContentType(org.mockserver.model.MediaType.APPLICATION_JSON));
    }
    private void mockGetStudentByStudentIdSuccess(StudentResponseModel model) throws JsonProcessingException {
        String jsonBody = objectMapper.writeValueAsString(model);
        mockServerClient.when(HttpRequest.request("/api/v1/students/" + model.studentId()))
                .respond(HttpResponse.response(jsonBody)
                        .withStatusCode(200)
                        .withContentType(org.mockserver.model.MediaType.APPLICATION_JSON));
    }
    private void mockGetStudentByStudentIdException(String studentId, int responseCode) {
        mockServerClient.when(HttpRequest.request("/api/v1/students/" + studentId))
                .respond(HttpResponse.response()
                        .withStatusCode(responseCode)
                        .withContentType(org.mockserver.model.MediaType.APPLICATION_JSON));
    }


    @Test @Order(1)
    public void whenGetAllEnrollments_ReturnEventStream() {
        webTestClient.get()
                .uri("/api/v1/enrollments")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(EnrollmentResponseModel.class)
                .getResponseBody()
                .as(StepVerifier::create)
                .expectNextCount(testData.dbSize) // read 2 items
                .thenCancel()
                .verify();
    }

    @Test @Order(2)
    public void whenGetAllEnrollments_thenReturnFluxOfTwoEnrollmentResponseModels() {
        webTestClient.get()
                .uri("/api/v1/enrollments")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .returnResult(EnrollmentResponseModel.class)
                .getResponseBody()
                .collectList()
                .as(StepVerifier::create)
                .assertNext(list -> assertEquals(testData.dbSize.intValue(), list.size()))
                .verifyComplete();
    }

    @Test @Order(3)
    public void whenAddEnrollment_withNonExistingCourseId_thenThrowNotFoundException() {
        try {
            mockGetStudentByStudentIdSuccess(testData.student1ResponseModel);
            mockGetCourseByCourseIdException(TestData.NON_EXISTING_COURSEID, 404);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment_withNonExistingCourseId_RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Course with id=" + TestData.NON_EXISTING_COURSEID + " is not found");

        StepVerifier.create(enrollmentRepository.count())
                .expectNext(testData.dbSize)
                .verifyComplete();
    }

    @Test @Order(4)
    public void whenAddValidEnrollmentRequest_thenReturnEnrollmentResponseModel() {
        try {
            mockGetStudentByStudentIdSuccess(testData.student1ResponseModel);
            mockGetCourseByCourseIdSuccess(testData.course1ResponseModel);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment1RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(EnrollmentResponseModel.class)
                .value(resp -> {
                    assertNotNull(resp);
                    assertNotNull(resp.enrollmentId());
                    assertEquals(testData.enrollment1RequestModel.enrollmentYear(), resp.enrollmentYear());
                    assertEquals(testData.enrollment1RequestModel.semester(), resp.semester());
                    assertEquals(testData.enrollment1RequestModel.studentId(), resp.studentId());
                    assertEquals(testData.student1ResponseModel.firstName(), resp.studentFirstName());
                    assertEquals(testData.student1ResponseModel.lastName(), resp.studentLastName());
                    assertEquals(testData.enrollment1RequestModel.courseId(), resp.courseId());
                    assertEquals(testData.course1ResponseModel.courseName(), resp.courseName());
                    assertEquals(testData.course1ResponseModel.courseNumber(), resp.courseNumber());
                });

        StepVerifier.create(enrollmentRepository.count())
                .expectNext(testData.dbSize + 1)
                .verifyComplete();
    }

    @Test @Order(5)
    void whenGetEnrollmentWithExistingEnrollmentId_thenReturnEnrollmentResponseModel() {
        webTestClient.get()
                .uri("/api/v1/enrollments/{id}", testData.enrollment1.getEnrollmentId())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(EnrollmentResponseModel.class)
                .value(resp -> {
                    assertNotNull(resp);
                    assertEquals(testData.enrollment1.getEnrollmentId(), resp.enrollmentId());
                });
    }

    @Test @Order(6)
    public void whenGetEnrollmentByEnrollmentId_withNonExistingEnrollmentId_thenThrowNotFoundException() {
        webTestClient.get()
                .uri("/api/v1/enrollments/{id}", TestData.NON_EXISTING_ENROLLMENTID)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Enrollment with id=" + TestData.NON_EXISTING_ENROLLMENTID + " is not found");
    }

    @Test @Order(7)
    public void whenGetEnrollmentByEnrollmentId_withInvalidEnrollmentId_thenThrowUnprocessableEntityException() {
        webTestClient.get()
                .uri("/api/v1/enrollments/{id}", TestData.INVALID_ENROLLMENTID)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("enrollment id is invalid: " + TestData.INVALID_ENROLLMENTID);
    }

    @Test @Order(8)
    public void whenAddEnrollment_withNonExistingStudentId_thenThrowNotFoundException() {
        try {
            mockGetStudentByStudentIdException(TestData.NON_EXISTING_STUDENTID, 404);
            mockGetCourseByCourseIdSuccess(testData.course2ResponseModel);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment_withNonExistingStudentId_RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Student with id=" + TestData.NON_EXISTING_STUDENTID + " is not found");

        StepVerifier.create(enrollmentRepository.count())
                .expectNext(testData.dbSize)
                .verifyComplete();
    }

    @Test @Order(9)
    public void whenAddEnrollment_withInvalidStudentId_thenThrowUnprocessableEntityException() {
        try {
            mockGetStudentByStudentIdException(TestData.INVALID_STUDENTID, 422);
            mockGetCourseByCourseIdSuccess(testData.course2ResponseModel);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment_withInvalidStudentId_RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("student id is invalid: " + TestData.INVALID_STUDENTID);
    }

    @Test @Order(10)
    public void whenAddEnrollment_withInvalidCourseId_thenThrowUnprocessableEntityException() {
        try {
            mockGetStudentByStudentIdSuccess(testData.student1ResponseModel);
            mockGetCourseByCourseIdException(TestData.INVALID_COURSEID, 422);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment_withInvalidCourseId_RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("course id is invalid: " + TestData.INVALID_COURSEID);
    }

    @Test @Order(11)
    public void whenUpdateEnrollment_withExistingEnrollmentId_thenReturnEnrollmentResponseModel() throws JsonProcessingException {
        mockGetStudentByStudentIdSuccess(testData.student2ResponseModel);
        mockGetCourseByCourseIdSuccess(testData.course2ResponseModel);

        webTestClient.put()
                .uri("/api/v1/enrollments/{id}", testData.enrollment1.getEnrollmentId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment2RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(EnrollmentResponseModel.class)
                .value(resp -> {
                    assertNotNull(resp);
                    assertEquals(testData.enrollment2RequestModel.enrollmentYear(), resp.enrollmentYear());
                    assertEquals(testData.enrollment2RequestModel.semester(), resp.semester());
                    assertEquals(testData.student2ResponseModel.firstName(), resp.studentFirstName());
                    assertEquals(testData.student2ResponseModel.lastName(), resp.studentLastName());
                    assertEquals(testData.course2ResponseModel.courseId(), resp.courseId());
                    assertEquals(testData.course2ResponseModel.courseName(), resp.courseName());
                    assertEquals(testData.course2ResponseModel.courseNumber(), resp.courseNumber());
                });
    }

    @Test @Order(12)
    public void whenUpdateEnrollment_withNonExistingEnrollmentId_thenThrowNotFoundException() throws JsonProcessingException {
        mockGetStudentByStudentIdSuccess(testData.student2ResponseModel);
        mockGetCourseByCourseIdSuccess(testData.course2ResponseModel);

        webTestClient.put()
                .uri("/api/v1/enrollments/{id}", TestData.NON_EXISTING_ENROLLMENTID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment2RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Enrollment with id=" + TestData.NON_EXISTING_ENROLLMENTID + " is not found");
    }

    @Test @Order(13)
    public void whenUpdateEnrollment_withInvalidEnrollmentId_thenThrowUnprocessableEntityException() throws JsonProcessingException {
        mockGetStudentByStudentIdSuccess(testData.student2ResponseModel);
        mockGetCourseByCourseIdSuccess(testData.course2ResponseModel);

        webTestClient.put()
                .uri("/api/v1/enrollments/{id}", TestData.INVALID_ENROLLMENTID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment2RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("enrollment id is invalid: " + TestData.INVALID_ENROLLMENTID);
    }

    @Test @Order(14)
    public void whenDeleteWithNonExistingEnrollmentId_thenReturnNotFound() {
        webTestClient.delete()
                .uri("/api/v1/enrollments/{id}", TestData.NON_EXISTING_ENROLLMENTID)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Enrollment with id=" + TestData.NON_EXISTING_ENROLLMENTID + " is not found");
    }

    @Test @Order(15)
    public void whenDeleteWithInvalidEnrollmentId_thenReturnUnprocessableEntity() {
        webTestClient.delete()
                .uri("/api/v1/enrollments/{id}", TestData.INVALID_ENROLLMENTID)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("enrollment id is invalid: " + TestData.INVALID_ENROLLMENTID);
    }

    @Test @Order(16)
    public void whenDeleteWithExistingEnrollmentId_thenReturnEnrollmentResponseModel() {
        webTestClient.delete()
                .uri("/api/v1/enrollments/{id}", testData.enrollment1.getEnrollmentId())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(EnrollmentResponseModel.class)
                .value(resp -> assertEquals(testData.enrollment1.getEnrollmentId(), resp.enrollmentId()));

        StepVerifier.create(enrollmentRepository.count())
                .expectNext(testData.dbSize - 1)
                .verifyComplete();
    }


    @Test @Order(17)
    public void whenAddEnrollment_studentsService500_thenPropagate() {
        try {
            mockGetStudentByStudentIdException(testData.student1ResponseModel.studentId(), 500);
            mockGetCourseByCourseIdSuccess(testData.course1ResponseModel);
        } catch (JsonProcessingException e) { throw new RuntimeException(e); }

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(testData.enrollment1RequestModel), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError();
    }





    @Test
    @Order(19)
    void addEnrollment_missingStudentId_returns422() {
        var bad = new EnrollmentRequestModel(
                testData.enrollment1RequestModel.enrollmentYear(),
                testData.enrollment1RequestModel.semester(),
                null, // missing studentId
                testData.enrollment1RequestModel.courseId()
        );

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(bad), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Student Id is required");
    }




    @Test
    @Order(21)
    void addEnrollment_missingSemester_returns422() {
        var bad = new EnrollmentRequestModel(
                testData.enrollment1RequestModel.enrollmentYear(),
                null,
                testData.enrollment1RequestModel.studentId(),
                testData.enrollment1RequestModel.courseId()
        );

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(bad), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Semester is required");
    }



    @Test
    @Order(22)
    void addEnrollment_withInvalidYear_returns422_andTriggersInvalidEnrollmentYearHandler() {
        var bad = new EnrollmentRequestModel(
                1999,
                testData.enrollment1RequestModel.semester(),
                testData.enrollment1RequestModel.studentId(),
                testData.enrollment1RequestModel.courseId()
        );

        webTestClient.post()
                .uri("/api/v1/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(bad), EnrollmentRequestModel.class)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message")
                .isEqualTo("Enrollment year must be between 2000 and this year + 1");
    }


}
