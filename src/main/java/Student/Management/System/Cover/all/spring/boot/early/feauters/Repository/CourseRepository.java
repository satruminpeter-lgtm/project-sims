package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Course;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByName(String name);

    boolean existsByNameAndIdNot(@NotBlank String name, Long id);

    boolean existsByCodeAndIdNot(@NotBlank String code, Long id);

    boolean existsByName(@NotBlank String name);   // <-- fixed

    boolean existsByCode(@NotBlank String code);
}

