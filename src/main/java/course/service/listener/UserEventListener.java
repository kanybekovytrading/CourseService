package course.service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventListener {

    /**
     * Слушает событие "user-registered" из Kafka
     * Когда пользователь регистрируется в User Service,
     * Course Service получает уведомление
     */
    @KafkaListener(
            topics = "user-registered",
            groupId = "course-service-group"
    )
    public void handleUserRegistered(Map<String, Object> event) {
        log.info("===== Получено событие UserRegistered из Kafka =====");
        log.info("UserId: {}", event.get("userId"));
        log.info("Name: {}", event.get("name"));
        log.info("Email: {}", event.get("email"));
        log.info("Phone: {}", event.get("phone"));

        // Здесь можно добавить бизнес-логику:
        // - Отправить приветственное письмо с каталогом курсов
        // - Дать бонусные баллы новому пользователю
        // - Сохранить пользователя в локальную таблицу для аналитики

        log.info("Обработка события завершена");
    }

    /**
     * Слушает событие "user-enrolled" из Kafka
     */
    @KafkaListener(
            topics = "user-enrolled",
            groupId = "course-service-group"
    )
    public void handleUserEnrolled(Map<String, Object> event) {
        log.info("===== Получено событие UserEnrolled из Kafka =====");
        log.info("UserId: {}", event.get("userId"));
        log.info("CourseId: {}", event.get("courseId"));
        log.info("Email: {}", event.get("email"));

        // Здесь можно:
        // - Обновить статистику курса
        // - Отправить уведомление инструктору
        // - Запустить автоматическую рассылку материалов

        log.info("Событие записи обработано");
    }
}
