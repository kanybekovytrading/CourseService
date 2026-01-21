package course.service.client;

import course.service.dto.client.EnrollmentEmailRequest;
import course.service.dto.client.EnrollmentSmsRequest;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationClient {

    private final RestTemplate restTemplate;

    @Value("${notification-service.url:http://localhost:8083}")
    private String notificationServiceUrl;

    /**
     * Отправка email уведомления о записи на курс
     * Использует RestTemplate (синхронный вызов)
     */
    public void sendEnrollmentEmail(String email, String courseName, String userName) {
        log.info("Отправка email уведомления на {} о курсе {}", email, courseName);

        String url = notificationServiceUrl + "/api/notifications/email/enrollment";

        EnrollmentEmailRequest request = new EnrollmentEmailRequest(
                email,
                userName,
                courseName
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<EnrollmentEmailRequest> entity = new HttpEntity<>(request, headers);

        try {
            // RestTemplate - синхронный вызов (блокирующий)
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Email успешно отправлен на {}", email);
            } else {
                log.warn("Ошибка отправки email: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Ошибка вызова Notification Service через RestTemplate: {}",
                    e.getMessage());
            // Не прерываем процесс если email не отправился
        }
    }

    /**
     * Отправка SMS уведомления
     */
    public void sendEnrollmentSms(String phone, String courseName) {
        log.info("Отправка SMS на {} о курсе {}", phone, courseName);

        String url = notificationServiceUrl + "/api/notifications/sms/enrollment";

        EnrollmentSmsRequest request = new EnrollmentSmsRequest(phone, courseName);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    request,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("SMS успешно отправлено на {}", phone);
            }

        } catch (Exception e) {
            log.error("Ошибка отправки SMS: {}", e.getMessage());
        }
    }
}

