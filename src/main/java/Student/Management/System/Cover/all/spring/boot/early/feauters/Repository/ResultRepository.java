package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository extends JpaRepository<Result,Long> {
    //find a result by exact marks
    Optional<Result> findByMarks(Double marks);

    //find all result for a specific student
    List<Result> findByStudentId(Long studentId);

    //find result for a specific subject
    @Query("SELECT r FROM Result r WHERE r.subject.id = :subjectId")
    List<Result> findBySubjectId(@Param("subjectId") Long subjectId);


    //find all result for a specific teacher
    List<Result> findByTeacherId(Long teacherId);

    // Find all results above a certain mark (example of query derivation)
    List<Result> findByMarksGreaterThan(Double marks);

    // Optional: find by student and subject (composite query)
    Optional<Result> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

}
