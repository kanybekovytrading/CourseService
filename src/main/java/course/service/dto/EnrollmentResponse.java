package course.service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentResponse {
    private boolean success;
    private String message;
    private Long enrollmentId;
}