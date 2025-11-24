package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.HeadDpt;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Teacher;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface HeadDptRepository extends JpaRepository<HeadDpt,Long> {
    // Find a Head by associated user email (already exists)
    Optional<HeadDpt> findByUser_Email(String email);

    // Find by department name (directly from the related Department entity)
    Optional<HeadDpt> findByDepartment_Name(String departmentName);

    // Find all heads with gender filter (enum based query)
    List<HeadDpt> findByGender(String gender);

    @Query("SELECT h FROM HeadDpt h WHERE LOWER(CONCAT(h.firstName, ' ', h.lastName)) = LOWER(:fullName)")
    Optional<HeadDpt> findByFullName(@Param("fullName") String fullName);


    // Find heads for a list of department IDs
    List<HeadDpt> findByDepartmentId(Long departmentIds);

    @EntityGraph(attributePaths = {"user", "department"})
    List<HeadDpt> findAll();

    //Custom method with keyword search on first or last name
    List<HeadDpt> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstNameKeyword, String lastNameKeyword);

}
