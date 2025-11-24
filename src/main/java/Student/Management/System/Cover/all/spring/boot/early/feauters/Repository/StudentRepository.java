package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface StudentRepository extends JpaRepository<Student,Long> {
    //find student by user email
    @EntityGraph(attributePaths = {"user", "department", "course", "subjects", "results"})
    Optional<Student> findByUserEmail(String email);

    //find student by name
//    @EntityGraph(attributePaths = {"user","department","course","subjects"})
//    Optional<Student> findByName(String firstName);

    @EntityGraph(attributePaths = {"user","department","course","subjects"})
    Optional<Student> findByFirstNameAndLastNameIgnoreCase(String firstName, String lastName);


    // Fetch all students including their subjects and results to avoid N+1 problem
    @EntityGraph(attributePaths = {"user", "department", "course", "subjects", "results"})
    List<Student> findAll();

    // Fetch all students for a specific department
    @EntityGraph(attributePaths = {"user", "course", "subjects", "results"})
    List<Student> findByDepartmentId(Long departmentId);

    // Fetch all students for a specific course
    @EntityGraph(attributePaths = {"user", "department", "subjects", "results"})
    List<Student> findByCourseId(Long courseId);

    //  Fetch students who are enrolled in a specific subject
    @EntityGraph(attributePaths = {"user", "department", "course", "results"})
    List<Student> findDistinctBySubjectsId(Long subjectId);

    //Fetch students who have results for a specific subject
    @EntityGraph(attributePaths = {"user", "department", "course", "subjects", "results"})
    List<Student> findDistinctByResultsSubjectId(Long subjectId);



}
