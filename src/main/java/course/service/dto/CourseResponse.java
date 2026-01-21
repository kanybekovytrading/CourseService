package course.service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String instructor;
    private BigDecimal price;
    private Integer durationWeeks;
    private Integer totalSeats;
    private Integer availableSeats;
    private LocalDateTime createdAt;
}