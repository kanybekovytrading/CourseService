package course.service.service;

import course.service.client.NotificationClient;
import course.service.dto.CourseRequest;
import course.service.dto.CourseResponse;
import course.service.dto.EnrollmentRequest;
import course.service.dto.EnrollmentResponse;
import course.service.entity.Course;
import course.service.entity.Enrollment;
import course.service.repo.CourseRepository;
import course.service.repo.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationClient notificationClient; // RestTemplate

    /**
     * Создать новый курс
     */
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        log.info("Создание курса: {}", request.getTitle());

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .instructor(request.getInstructor())
                .price(request.getPrice())
                .durationWeeks(request.getDurationWeeks())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .build();

        course = courseRepository.save(course);

        log.info("Курс создан с ID: {}", course.getId());

        return mapToCourseResponse(course);
    }

    /**
     * Получить курс по ID
     */
    public CourseResponse getCourseById(Long courseId) {
        log.info("Получение курса с ID: {}", courseId);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        return mapToCourseResponse(course);
    }

    /**
     * Получить все курсы
     */
    public List<CourseResponse> getAllCourses() {
        log.info("Получение всех курсов");

        return courseRepository.findAll().stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    /**
     * Получить курсы со свободными местами
     */
    public List<CourseResponse> getAvailableCourses() {
        log.info("Получение курсов со свободными местами");

        return courseRepository.findByAvailableSeatsGreaterThan(0).stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    /**
     * Записать пользователя на курс
     * Использует RestTemplate для отправки уведомлений
     */
    @Transactional
    public EnrollmentResponse enrollUser(EnrollmentRequest request) {
        log.info("Запись пользователя {} на курс {}",
                request.getUserId(), request.getCourseId());

        // Проверяем что курс существует
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Проверяем наличие мест
        if (course.getAvailableSeats() <= 0) {
            return EnrollmentResponse.builder()
                    .success(false)
                    .message("No available seats in this course")
                    .build();
        }

        // Проверяем что пользователь еще не записан
        if (enrollmentRepository.existsByUserIdAndCourseId(
                request.getUserId(), request.getCourseId())) {

            return EnrollmentResponse.builder()
                    .success(false)
                    .message("User already enrolled in this course")
                    .build();
        }

        // Создаем запись
        Enrollment enrollment = Enrollment.builder()
                .userId(request.getUserId())
                .courseId(request.getCourseId())
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .build();

        enrollment = enrollmentRepository.save(enrollment);

        // Уменьшаем количество свободных мест
        course.setAvailableSeats(course.getAvailableSeats() - 1);
        courseRepository.save(course);

        log.info("Пользователь {} записан на курс {}. Осталось мест: {}",
                request.getUserId(), course.getTitle(), course.getAvailableSeats());

        // ===== RESTTEMPLATE: Отправляем уведомление через Notification Service =====
        try {

            notificationClient.sendEnrollmentSms(
                    request.getUserPhone(),
                    course.getTitle()
            );

        } catch (Exception e) {
            log.error("Ошибка отправки уведомления: {}", e.getMessage());
            // Продолжаем даже если уведомление не отправилось
        }

        return EnrollmentResponse.builder()
                .success(true)
                .message("Successfully enrolled to course: " + course.getTitle())
                .enrollmentId(enrollment.getId())
                .build();
    }

    /**
     * Получить все записи пользователя
     */
    public List<Enrollment> getUserEnrollments(Long userId) {
        log.info("Получение записей пользователя {}", userId);
        return enrollmentRepository.findByUserId(userId);
    }

    private CourseResponse mapToCourseResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .instructor(course.getInstructor())
                .price(course.getPrice())
                .durationWeeks(course.getDurationWeeks())
                .totalSeats(course.getTotalSeats())
                .availableSeats(course.getAvailableSeats())
                .createdAt(course.getCreatedAt())
                .build();
    }
}