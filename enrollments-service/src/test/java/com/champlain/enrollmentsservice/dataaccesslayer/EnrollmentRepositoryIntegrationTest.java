package com.champlain.enrollmentsservice.dataaccesslayer;

import com.champlain.enrollmentsservice.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
@ActiveProfiles("test")
class EnrollmentRepositoryIntegrationTest {

    @Autowired
    EnrollmentRepository enrollmentRepository;

    TestData testData = new TestData();

    @BeforeEach
    void setup() {
        StepVerifier.create(
                enrollmentRepository.deleteAll()
                        .thenMany(enrollmentRepository.saveAll(Flux.just(testData.enrollment1, testData.enrollment2)))
                        .then()
        ).verifyComplete();
    }

    @Test
    void findEnrollmentByEnrollmentId_withExistingId_shouldReturnEnrollment() {
        StepVerifier
                .create(enrollmentRepository.findEnrollmentByEnrollmentId(testData.enrollment1.getEnrollmentId()))
                .assertNext(found -> {
                    assertNotNull(found);
                    assertEquals(testData.enrollment1.getEnrollmentId(), found.getEnrollmentId());
                })
                .verifyComplete();
    }

    @Test
    void findEnrollmentByEnrollmentId_withNonExistingId_shouldReturnEmptyMono() {
        StepVerifier.create(
                enrollmentRepository.findEnrollmentByEnrollmentId(TestData.NON_EXISTING_ENROLLMENTID)
        ).verifyComplete();
    }

}
