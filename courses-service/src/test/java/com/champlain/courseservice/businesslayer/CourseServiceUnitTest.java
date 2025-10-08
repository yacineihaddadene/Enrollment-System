package com.champlain.courseservice.businesslayer;

import com.champlain.courseservice.dataaccesslayer.Course;
import com.champlain.courseservice.dataaccesslayer.CourseRepository;
import com.champlain.courseservice.exceptionhandling.exceptions.CourseNotFoundException;
import com.champlain.courseservice.presentationlayer.CourseRequestModel;
import com.champlain.courseservice.presentationlayer.CourseResponseModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceUnitTest {

    @InjectMocks
    private CourseServiceImpl courseService;

    @Mock
    private CourseRepository courseRepository;

    Course course1 = Course.builder()
            .id(1)
            .courseId(UUID.randomUUID().toString())
            .courseNumber("cat-420")
            .courseName("Web Services")
            .numHours(45)
            .numCredits(3.0)
            .department("Computer Science")
            .build();

    Course course2 = Course.builder()
            .id(2)
            .courseId(UUID.randomUUID().toString())
            .courseNumber("cat-421")
            .courseName("Advanced Web Services")
            .numHours(45)
            .numCredits(3.0)
            .department("Computer Science")
            .build();

    Course course3 = Course.builder()
            .id(3)
            .courseId(UUID.randomUUID().toString())
            .courseNumber("cat-422")
            .courseName("Web Services Security")
            .numHours(45)
            .numCredits(3.0)
            .department("Computer Science")
            .build();

    @Test
    void addCourse_shouldReturnCourseResponseModel() {
        when(courseRepository.save(any(Course.class)))
                .thenReturn(Mono.just(course1));

        CourseRequestModel req = new CourseRequestModel(
                "cat-420", "Web Services Testing", 45, 0.0, "Computer Science"
        );

        Mono<CourseResponseModel> result = courseService.addCourse(Mono.just(req));

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res.courseId());
                    assertEquals(req.courseNumber(), res.courseNumber());
                })
                .verifyComplete();
    }

    @Test
    void addCourse_propagatesRepositoryError() {
        when(courseRepository.save(any(Course.class)))
                .thenReturn(Mono.error(new RuntimeException("db down")));

        CourseRequestModel req = new CourseRequestModel(
                "cat-999", "Err", 10, 1.0, "CS");

        StepVerifier.create(courseService.addCourse(Mono.just(req)))
                .expectError(RuntimeException.class)
                .verify();
    }


    @Test
    void whenGetAllCourses_thenReturnAllCourses() {
        when(courseRepository.findAll())
                .thenReturn(Flux.just(course1, course2, course3));

        Flux<CourseResponseModel> result = courseService.getAllCourses();

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertNotNull(r.courseId());
                    assertEquals(course1.getCourseNumber(), r.courseNumber());
                })
                .assertNext(r -> assertEquals("cat-421", r.courseNumber()))
                .assertNext(r -> assertEquals("cat-422", r.courseNumber()))
                .verifyComplete();
    }

    @Test
    void getCourseByCourseId_withExistingId_thenReturnCourseResponseModel() {
        when(courseRepository.findCourseByCourseId(course1.getCourseId()))
                .thenReturn(Mono.just(course1));

        StepVerifier.create(courseService.getCourseById(course1.getCourseId()))
                .assertNext(r -> {
                    assertEquals(course1.getCourseId(), r.courseId());
                    assertEquals(course1.getCourseNumber(), r.courseNumber());
                })
                .verifyComplete();
    }

    @Test
    void getCourseByCourseId_withNonExistingId_thenThrowNotFoundException() {
        when(courseRepository.findCourseByCourseId("nope"))
                .thenReturn(Mono.empty());

        StepVerifier.create(courseService.getCourseById("nope"))
                .expectError(CourseNotFoundException.class)
                .verify();
    }

    @Test
    void updateCourseByCourseId_withExistingCourseId_thenReturnUpdatedCourseResponseModel() {
        Course updated = Course.builder()
                .id(course1.getId())
                .courseId(course1.getCourseId())
                .courseNumber("cat-999")
                .courseName("Updated")
                .numHours(30)
                .numCredits(2.0)
                .department("CS")
                .build();

        when(courseRepository.findCourseByCourseId(course1.getCourseId()))
                .thenReturn(Mono.just(course1));
        when(courseRepository.save(any(Course.class)))
                .thenReturn(Mono.just(updated));

        CourseRequestModel req = new CourseRequestModel("cat-999", "Updated", 30, 2.0, "CS");

        StepVerifier.create(courseService.updateCourseByCourseId(Mono.just(req), course1.getCourseId()))
                .assertNext(r -> {
                    assertEquals(course1.getCourseId(), r.courseId());
                    assertEquals("cat-999", r.courseNumber());
                })
                .verifyComplete();
    }

    @Test
    void updateCourseByCourseId_withNonExistingCourseId_thenThrowNotFoundException() {
        when(courseRepository.findCourseByCourseId("missing"))
                .thenReturn(Mono.empty());

        CourseRequestModel req = new CourseRequestModel("x", "y", 10, 1.0, "z");

        StepVerifier.create(courseService.updateCourseByCourseId(Mono.just(req), "missing"))
                .expectError(CourseNotFoundException.class)
                .verify();
    }

    @Test
    void deleteCourseByCourseId_withExistingCourseId_ReturnsDeletedCourseId() {
        when(courseRepository.findCourseByCourseId(course1.getCourseId()))
                .thenReturn(Mono.just(course1));
        when(courseRepository.delete(course1))
                .thenReturn(Mono.empty());

        StepVerifier.create(courseService.deleteCourseByCourseId(course1.getCourseId()))
                .assertNext(r -> assertEquals(course1.getCourseId(), r.courseId()))
                .verifyComplete();
    }

    @Test
    void deleteCourseByCourseId_withNonExistingCourseId_thenThrowNotFoundException() {
        when(courseRepository.findCourseByCourseId("missing"))
                .thenReturn(Mono.empty());

        StepVerifier.create(courseService.deleteCourseByCourseId("missing"))
                .expectError(CourseNotFoundException.class)
                .verify();
    }

    @Test
    void getAllCourses_whenRepositoryEmpty_thenReturnEmptyFlux() {
        when(courseRepository.findAll()).thenReturn(Flux.empty());

        StepVerifier.create(courseService.getAllCourses())
                .expectNextCount(0)
                .verifyComplete();
    }




}
