package course.service.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequest {
    private String title;
    private String description;
    private String instructor;
    private BigDecimal price;
    private Integer durationWeeks;
    private Integer totalSeats;
}
