package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Subject;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject,Long> {
   //fetch a subject by name
    Optional<Subject> findByName(String name);
    //fetch subject by code
    Optional<Subject> findByCode(String code);
    //fetch all subject fo a course, including teacher and student
    @EntityGraph(attributePaths = {"teacher","students"})
    List<Subject> findByCourseId(Long courseId);
    //fetch all subjects for a teacher
    @EntityGraph(attributePaths = {"students","course"})
    List<Subject> findByTeacherId(Long teacherId);
    //Fetch all subjects that have at least one student enrolled
    @EntityGraph(attributePaths = {"students"})
    List<Subject> findDistinctByStudentsIsNotEmpty();

}
