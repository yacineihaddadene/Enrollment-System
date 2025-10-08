package com.champlain.courseservice.dataaccesslayer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataR2dbcTest
@ActiveProfiles("test")
class CourseRepositoryIntegrationTest {

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void setupDB() {
        StepVerifier
                .create(courseRepository.deleteAll())
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    void findCourseByCourseId_shouldSucceedWhenExistingId() {
        // arrange
        String courseId = UUID.randomUUID().toString();
        Course course = Course.builder()
                .courseId(courseId)
                .courseNumber("cat-420")
                .courseName("Web Services")
                .numHours(45)
                .numCredits(3.0)
                .department("Computer Science")
                .build();

        StepVerifier.create(courseRepository.save(course))
                .assertNext(inserted -> {
                    assertNotNull(inserted);
                    assertEquals(courseId, inserted.getCourseId());
                })
                .verifyComplete();

        StepVerifier.create(courseRepository.findCourseByCourseId(courseId))
                .assertNext(found -> {
                    assertNotNull(found);
                    assertEquals(courseId, found.getCourseId());
                })
                .verifyComplete();
    }

    @Test
    void findCourseByCourseId_shouldFailWhenNonExistingId() {
        StepVerifier.create(courseRepository.findCourseByCourseId("non-existing-id"))
                .expectComplete()
                .verify();
    }

}
