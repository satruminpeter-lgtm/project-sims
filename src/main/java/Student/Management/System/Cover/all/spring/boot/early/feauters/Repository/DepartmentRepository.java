package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department,Long> {
    // Find by department name (already existing)
    Optional<Department> findByName(String name);

    // Find all departments with code starting with a prefix (useful for filtering)
    List<Department> findByCodeStartingWith(String prefix);

    //  Find all departments with description containing a keyword (search feature)
    List<Department> findByDescriptionContainingIgnoreCase(String keyword);

    //  Find by head ID (relationship query)
    Optional<Department> findByHeadDptId(Long headId);

}
