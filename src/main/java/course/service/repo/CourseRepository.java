package course.service.repo;

import course.service.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByAvailableSeatsGreaterThan(Integer seats);
    List<Course> findByInstructor(String instructor);
}