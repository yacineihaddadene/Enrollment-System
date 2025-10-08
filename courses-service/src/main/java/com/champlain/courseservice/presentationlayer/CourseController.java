package com.champlain.courseservice.presentationlayer;

import com.champlain.courseservice.businesslayer.CourseService;
import com.champlain.courseservice.exceptionhandling.exceptions.InvalidInputException;
import com.champlain.courseservice.validation.RequestValidation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
@RequestMapping("api/v1/courses")
public class CourseController {

    private static final int UUID_LEN = 36;

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping(value = "", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CourseResponseModel> getAllCourses() {
        return courseService.getAllCourses();
    }

    // GET /{courseId}
    @GetMapping(value = "/{courseId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CourseResponseModel>> getCourseById(@PathVariable String courseId) {
        return Mono.just(courseId)
                .filter(id -> id.length() == UUID_LEN)
                .switchIfEmpty(Mono.error(new InvalidInputException("Provided course id is invalid: " + courseId)))
                .flatMap(courseService::getCourseById)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<CourseResponseModel>> addCourse(@RequestBody Mono<CourseRequestModel> request) {
        return request
                .map(req -> {
                    if (req.courseName() == null || req.courseName().isBlank()) {
                        throw new InvalidInputException("Course name is required");
                    }
                    if (req.numHours() == null || req.numHours() <= 0) {
                        throw new InvalidInputException("Course hours must be greater than 0");
                    }
                    if (req.numCredits() == null || req.numCredits() < 0) {
                        throw new InvalidInputException("Course credits must be zero or greater");
                    }

                    return req;
                })
                .flatMap(validReq -> this.courseService.addCourse(Mono.just(validReq)))
                .map(saved -> ResponseEntity.status(201).body(saved));
    }


    // PUT /{courseId}
    @PutMapping(value = "/{courseId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CourseResponseModel>> updateCourseByCourseId(
            @PathVariable String courseId,
            @RequestBody Mono<CourseRequestModel> courseRequestModel) {

        Mono<CourseRequestModel> validated = RequestValidation.validateBody().apply(courseRequestModel);

        return Mono.just(courseId)
                .filter(id -> id.length() == UUID_LEN)
                .switchIfEmpty(Mono.error(new InvalidInputException("Provided course id is invalid: " + courseId)))
                // service signature: (Mono<CourseRequestModel>, String)
                .flatMap(id -> courseService.updateCourseByCourseId(validated, id))
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }

    // DELETE /{courseId}
    @DeleteMapping(value = "/{courseId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CourseResponseModel>> deleteCourseByCourseId(@PathVariable String courseId) {
        return Mono.just(courseId)
                .filter(id -> id.length() == UUID_LEN)
                .switchIfEmpty(Mono.error(new InvalidInputException("Provided course id is invalid: " + courseId)))
                .flatMap(courseService::deleteCourseByCourseId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}
