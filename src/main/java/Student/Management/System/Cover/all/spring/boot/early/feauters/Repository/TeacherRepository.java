package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Teacher;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TeacherRepository extends JpaRepository<Teacher,Long> {
    //fetch teacher by user email. including all associated subjects and results
    @EntityGraph(attributePaths = {"user","subjects","result","department"})
    Optional<Teacher> findByUserEmail(String email);

    @EntityGraph(attributePaths = {"user","subjects","result","department"})
    @Query("SELECT t FROM Teacher t WHERE LOWER(CONCAT(t.firstName, ' ', t.lastName)) = LOWER(:fullName)")
    Optional<Teacher> findByFullName(@Param("fullName") String fullName);

    //fetch all teacher in a departments
    @EntityGraph(attributePaths = {"user","subject"})
    List<Teacher> findByDepartmentId(Long departmentId);

    //fetch teacher who have at least one subject assigned
    @EntityGraph(attributePaths = {"user","subject"})
    List<Teacher> findDistinctBySubjectsIsNotEmpty();
}
