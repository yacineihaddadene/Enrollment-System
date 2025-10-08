package com.champlain.courseservice.presentationlayer;

import com.champlain.courseservice.dataaccesslayer.CourseRepository;
import com.champlain.courseservice.exceptionhandling.HttpErrorInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureWebTestClient
class CourseControllerIntegrationTest {

    @Autowired private WebTestClient webTestClient;
    @Autowired private CourseRepository courseRepository;

    private final long dbSize = 1000L;

    @BeforeEach
    void dbSetup() {
        StepVerifier.create(courseRepository.count())
                .assertNext(count -> assertEquals(dbSize, count))
                .verifyComplete();
    }

    @Test
    void getAllCoursesEventStream() {
        this.webTestClient.get()
                .uri("/api/v1/courses")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .returnResult(CourseResponseModel.class)
                .getResponseBody()
                .as(StepVerifier::create)
                .expectNextCount(dbSize)
                .verifyComplete();
    }

    @Test
    void addNewCourse_withValidRequestBody_shouldSucceed() {
        CourseRequestModel req = new CourseRequestModel(
                "cat-423", "Web Services Testing", 45, 3.0, "Computer Science");

        webTestClient.post()
                .uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CourseResponseModel.class)
                .value(res -> {
                    assertNotNull(res.courseId());
                    assertEquals(req.courseNumber(), res.courseNumber());
                    assertEquals(req.courseName(), res.courseName());
                    assertEquals(req.numHours(), res.numHours());
                    assertEquals(req.numCredits(), res.numCredits());
                    assertEquals(req.department(), res.department());
                });
    }
    @Test
    void getCourseByCourseId_shouldReturnUnProcessableEntity_WithInvalidId() {
        webTestClient.get()
                .uri("/api/v1/courses/{id}", "bad-id")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertTrue(err.getMessage().startsWith("Provided course id is invalid")));
    }

    @Test
    void addNewCourse_withMissingCourseName_shouldReturnUnProcessableEntity() {
        var body = resourceToString("courseRequestModel-missing-courseName-422.json");

        webTestClient.post()
                .uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertEquals("Course name is required", err.getMessage()));
    }

    @Test
    void addNewCourse_withMissingNumHours_shouldReturnUnProcessableEntity() {
        var body = resourceToString("courseRequestModel-missing-numHours-422.json");

        webTestClient.post()
                .uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertEquals("Course hours must be greater than 0", err.getMessage()));
    }

    @Test
    void addNewCourse_withMissingNumCredits_shouldReturnUnProcessableEntity() {
        var body = resourceToString("courseRequestModel-missing-numCredits-422.json");

        webTestClient.post()
                .uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertTrue(
                        err.getMessage().contains("Course credits must be")
                                || err.getMessage().contains("Course credits must be zero or greater")));
    }

    @Test
    void happyPath_CRUD_viaController() {
        // create
        CourseRequestModel create = new CourseRequestModel(
                "cat-500", "Created Via Test", 30, 2.0, "CS");
        String createdId =
                webTestClient.post()
                        .uri("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .bodyValue(create)
                        .exchange()
                        .expectStatus().isCreated()
                        .expectBody(CourseResponseModel.class)
                        .returnResult()
                        .getResponseBody()
                        .courseId();

        assertNotNull(createdId);

        webTestClient.get()
                .uri("/api/v1/courses/{id}", createdId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CourseResponseModel.class)
                .value(res -> assertEquals("cat-500", res.courseNumber()));

        CourseRequestModel update = new CourseRequestModel(
                "cat-501", "Updated", 40, 3.0, "CS");
        webTestClient.put()
                .uri("/api/v1/courses/{id}", createdId)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(update)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CourseResponseModel.class)
                .value(res -> {
                    assertEquals(createdId, res.courseId());
                    assertEquals("cat-501", res.courseNumber());
                });

        webTestClient.delete()
                .uri("/api/v1/courses/{id}", createdId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CourseResponseModel.class)
                .value(res -> assertEquals(createdId, res.courseId()));
    }


    @Test
    void getCourseByCourseId_shouldSucceedWithExistingId() {
        CourseRequestModel create = new CourseRequestModel(
                "cat-777", "Succeed Get", 30, 2.0, "CS");
        String createdId = webTestClient.post()
                .uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(create)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CourseResponseModel.class)
                .returnResult()
                .getResponseBody()
                .courseId();

        webTestClient.get()
                .uri("/api/v1/courses/{id}", createdId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CourseResponseModel.class)
                .value(res -> {
                    assertEquals(createdId, res.courseId());
                    assertEquals("cat-777", res.courseNumber());
                });
    }

    @Test
    void getCourseByCourseId_shouldReturnNotFound_WithNonExistingId() {
        String missing = java.util.UUID.randomUUID().toString();

        webTestClient.get()
                .uri("/api/v1/courses/{id}", missing)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertTrue(err.getMessage().toLowerCase().contains("not found")));
    }

    @Test
    void updateCourse_withInvalidCourseId_ShouldReturnUnProcessableEntity() {
        CourseRequestModel req = new CourseRequestModel("cat-xyz", "Upd", 30, 2.0, "CS");

        webTestClient.put()
                .uri("/api/v1/courses/{id}", "bad-id")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
                .expectBody(HttpErrorInfo.class)
                .value(err -> assertTrue(err.getMessage().startsWith("Provided course id is invalid")));
    }

    @Test
    void updateCourse_withNonExistingCourseId_ShouldReturnNotFound() {
        CourseRequestModel req = new CourseRequestModel("cat-888", "Upd", 30, 2.0, "CS");

        webTestClient.put()
                .uri("/api/v1/courses/{id}", java.util.UUID.randomUUID().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void deleteCourse_withNonExistingCourseId_shouldReturnNotFound() {
        webTestClient.delete()
                .uri("/api/v1/courses/{id}", java.util.UUID.randomUUID().toString())
                .exchange()
                .expectStatus().isNotFound();
    }



    private String resourceToString(String relativePath) {
        java.nio.file.Path TEST_RESOURCES_PATH = java.nio.file.Path.of("src/test/java/resources");
        try {
            return java.nio.file.Files.readString(TEST_RESOURCES_PATH.resolve(relativePath));
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Test
    void getAllCourses_whenNoCourses_shouldReturnEmptyStream() {
        reactor.test.StepVerifier.create(courseRepository.deleteAll()).verifyComplete();

        webTestClient.get().uri("/api/v1/courses")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange().expectStatus().is2xxSuccessful()
                .returnResult(CourseResponseModel.class)
                .getResponseBody()
                .as(StepVerifier::create)
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    void addNewCourse_withInvalidNumCredits_shouldReturnUnProcessableEntity() {
        String bad = """
            { "courseNumber":"cat-800","courseName":"BadCredits","numHours":30,
              "numCredits":-1.0,"department":"CS"}""";

        webTestClient.post().uri("/api/v1/courses")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .bodyValue(bad)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }



}
