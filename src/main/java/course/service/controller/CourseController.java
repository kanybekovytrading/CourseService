package course.service.controller;

import course.service.dto.CourseRequest;
import course.service.dto.CourseResponse;
import course.service.dto.EnrollmentRequest;
import course.service.dto.EnrollmentResponse;
import course.service.entity.Enrollment;
import course.service.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    /**
     * Создать курс
     * POST /api/courses
     */
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @RequestBody CourseRequest request
    ) {
        log.info("POST /api/courses - {}", request.getTitle());
        CourseResponse response = courseService.createCourse(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Получить курс по ID
     * GET /api/courses/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourse(@PathVariable Long id) {
        log.info("GET /api/courses/{}", id);
        CourseResponse response = courseService.getCourseById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Получить все курсы
     * GET /api/courses
     */
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        log.info("GET /api/courses");
        List<CourseResponse> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }

    /**
     * Получить курсы со свободными местами
     * GET /api/courses/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<CourseResponse>> getAvailableCourses() {
        log.info("GET /api/courses/available");
        List<CourseResponse> courses = courseService.getAvailableCourses();
        return ResponseEntity.ok(courses);
    }

    /**
     * Записать пользователя на курс
     * POST /api/courses/enroll
     */
    @PostMapping("/enroll")
    public ResponseEntity<EnrollmentResponse> enrollUser(
            @RequestBody EnrollmentRequest request
    ) {
        log.info("POST /api/courses/enroll - userId: {}, courseId: {}",
                request.getUserId(), request.getCourseId());

        EnrollmentResponse response = courseService.enrollUser(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Получить записи пользователя
     * GET /api/courses/enrollments/{userId}
     */
    @GetMapping("/enrollments/{userId}")
    public ResponseEntity<List<Enrollment>> getUserEnrollments(
            @PathVariable Long userId
    ) {
        log.info("GET /api/courses/enrollments/{}", userId);
        List<Enrollment> enrollments = courseService.getUserEnrollments(userId);
        return ResponseEntity.ok(enrollments);
    }
}
