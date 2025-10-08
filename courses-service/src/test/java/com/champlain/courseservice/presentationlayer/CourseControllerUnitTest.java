package com.champlain.courseservice.presentationlayer;

import com.champlain.courseservice.businesslayer.CourseService;
import com.champlain.courseservice.exceptionhandling.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseControllerUnitTest {

    @InjectMocks
    private CourseController courseController;

    @Mock
    private CourseService courseService;

    private final String VALID_ID = "bc89ba5d-4f42-44f3-ad1d-4723841d5402";
    private final String INVALID_ID = "short-id";

    @Test
    void whenAddCourse_withInvalidHours_thenThrowInvalidInputException() {
        CourseRequestModel req = new CourseRequestModel(
                "cat-423", "Web Services Testing", 0, 3.0, "Computer Science");

        Mono<ResponseEntity<CourseResponseModel>> result =
                courseController.addCourse(Mono.just(req));

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof InvalidInputException
                        && e.getMessage().equals("Course hours must be greater than 0"))
                .verify();
    }

    @Test
    void whenAddCourse_withValidData_thenReturnCourseResponseModel() {
        CourseRequestModel req = new CourseRequestModel(
                "cat-600", "Nice Course", 30, 2.0, "CS");

        CourseResponseModel resp = new CourseResponseModel(
                VALID_ID, req.courseNumber(), req.courseName(),
                req.numHours(), req.numCredits(), req.department());

        when(courseService.addCourse(any(Mono.class))).thenReturn(Mono.just(resp));

        StepVerifier.create(courseController.addCourse(Mono.just(req)))
                .assertNext(entity -> {
                    assertEquals(201, entity.getStatusCode().value());
                    assertEquals(VALID_ID, entity.getBody().courseId());
                })
                .verifyComplete();
    }

    @Test
    void whenGetCourseByCourseId_withInvalidCourseId_thenReturnInvalidInputException() {
        StepVerifier.create(courseController.getCourseById(INVALID_ID))
                .expectErrorMatches(e -> e instanceof InvalidInputException
                        && e.getMessage().startsWith("Provided course id is invalid"))
                .verify();
    }

    @Test
    void getCourseByCourseId_validCourseId_courseReturned() {
        CourseResponseModel resp = new CourseResponseModel(
                VALID_ID, "cat-100", "X", 10, 1.0, "CS");

        when(courseService.getCourseById(VALID_ID)).thenReturn(Mono.just(resp));

        StepVerifier.create(courseController.getCourseById(VALID_ID))
                .assertNext(entity -> {
                    assertEquals(200, entity.getStatusCode().value());
                    assertEquals(VALID_ID, entity.getBody().courseId());
                })
                .verifyComplete();
    }



    @Test
    void whenUpdateCourse_thenReturnCourseResponseModel() {
        CourseRequestModel req = new CourseRequestModel("cat-700", "Upd", 20, 2.0, "CS");
        CourseResponseModel resp = new CourseResponseModel(
                VALID_ID, "cat-700", "Upd", 20, 2.0, "CS");

        when(courseService.updateCourseByCourseId(any(Mono.class), any(String.class)))
                .thenReturn(Mono.just(resp));

        StepVerifier.create(courseController.updateCourseByCourseId(VALID_ID, Mono.just(req)))
                .assertNext(entity -> {
                    assertEquals(200, entity.getStatusCode().value());
                    assertEquals("cat-700", entity.getBody().courseNumber());
                })
                .verifyComplete();
    }

    @Test
    void whenUpdateCourse_withInvalidCourseId_thenReturnInvalidInputException() {
        CourseRequestModel req = new CourseRequestModel("cat", "n", 1, 0.0, "d");

        StepVerifier.create(courseController.updateCourseByCourseId(INVALID_ID, Mono.just(req)))
                .expectErrorMatches(e -> e instanceof InvalidInputException
                        && e.getMessage().startsWith("Provided course id is invalid"))
                .verify();
    }

    @Test
    void whenDeleteCourse_thenReturnCourseResponseModel() {
        CourseResponseModel resp = new CourseResponseModel(
                VALID_ID, "cat-900", "Del", 10, 1.0, "CS");
        when(courseService.deleteCourseByCourseId(VALID_ID)).thenReturn(Mono.just(resp));

        StepVerifier.create(courseController.deleteCourseByCourseId(VALID_ID))
                .assertNext(entity -> {
                    assertEquals(200, entity.getStatusCode().value());
                    assertEquals(VALID_ID, entity.getBody().courseId());
                })
                .verifyComplete();
    }

    @Test
    void whenDeleteCourse_withInvalidCourseId_thenReturnInvalidInputException() {
        StepVerifier.create(courseController.deleteCourseByCourseId(INVALID_ID))
                .expectErrorMatches(e -> e instanceof InvalidInputException
                        && e.getMessage().startsWith("Provided course id is invalid"))
                .verify();
    }
}
