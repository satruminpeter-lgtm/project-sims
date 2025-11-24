package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ResultService {

    private final SubjectRepository subjectRepository;
    private final ResultRepository resultRepository;
    private final StudentRepository studentRepository;

    // Create result
    @Transactional
    public ResultsResponse createResult(ResultsRequest dto) {
        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new IllegalStateException("Subject not found"));

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new IllegalStateException("Student not found"));

        if (!student.getSubjects().contains(subject)) {
            throw new IllegalStateException("Student is not enrolled in this subject");
        }

        Teacher teacher = subject.getTeacher();

        Result result = Result.builder()
                .student(student)
                .subject(subject)
                .teacher(teacher)
                .marks(dto.getMarks())
                .build();

        Result added = resultRepository.save(result);

        return new ResultsResponse(
                added.getId(),
                added.getMarks(),
                added.getSubject().getName(),
                added.getTeacher() != null ? added.getTeacher().getFullName() : "N/A"
        );
    }


    // Read all results (Admin)
    @Transactional(readOnly = true)
    public List<ResultsResponse> getAllResults() {
        return resultRepository.findAll()
                .stream()
                .map(result -> new ResultsResponse(
                        result.getId(),
                        result.getMarks(),
                        result.getSubject().getName(),
                        result.getTeacher() != null ? result.getTeacher().getFullName() : "N/A"
                ))
                .toList();
    }


    // Teacher sees ALL results for all subjects he teaches
    @Transactional(readOnly = true)
    public List<ResultsResponse> getResultsByTeacher(Long teacherId) {
        List<Result> results = resultRepository.findByTeacherId(teacherId);

        return results.stream()
                .map(result -> new ResultsResponse(
                        result.getId(),
                        result.getMarks(),
                        result.getSubject().getName(),
                        result.getTeacher() != null ? result.getTeacher().getFullName() : "N/A"
                ))
                .toList();
    }


    // Teacher views results for ONE subject only
    @Transactional(readOnly = true)
    public List<ResultsResponse> getResultsForTeacherBySubject(Long teacherId, Long subjectId) {

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new IllegalStateException("Subject not found"));

        if (!subject.getTeacher().getId().equals(teacherId)) {
            throw new IllegalStateException("You cannot view results for a subject you do not teach");
        }

        List<Result> results = resultRepository.findBySubjectId(subjectId);

        return results.stream()
                .map(r -> new ResultsResponse(
                        r.getId(),
                        r.getMarks(),
                        r.getSubject().getName(),
                        r.getTeacher().getFullName()
                ))
                .toList();
    }


    // Student sees ONLY his results
    @Transactional(readOnly = true)
    public List<ResultsResponse> getResultsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalStateException("Student not found"));

        return student.getResults()
                .stream()
                .map(r -> new ResultsResponse(
                        r.getId(),
                        r.getMarks(),
                        r.getSubject() != null ? r.getSubject().getName() : null,
                        r.getTeacher() != null ? r.getTeacher().getFullName() : "N/A"
                ))
                .toList();
    }


    // Update result
    public ResultsResponse updateResult(Long id, ResultsRequest dto) {
        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Result not found"));

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new IllegalStateException("Subject not found"));

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new IllegalStateException("Student not found"));

        if (!student.getSubjects().contains(subject)) {
            throw new IllegalStateException("Student is not enrolled in this subject");
        }

        Teacher teacher = subject.getTeacher();

        if (!result.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalStateException("You cannot update results for another teacher’s subject");
        }

        result.setStudent(student);
        result.setSubject(subject);
        result.setTeacher(teacher);
        result.setMarks(dto.getMarks());

        resultRepository.save(result);

        return new ResultsResponse(
                result.getId(),
                result.getMarks(),
                result.getSubject().getName(),
                result.getTeacher() != null ? result.getTeacher().getFullName() : "N/A"
        );
    }


    // Delete result
    public void deleteResults(Long resultId, Long teacherId) {
        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new IllegalStateException("Result not found"));

        if (!result.getTeacher().getId().equals(teacherId)) {
            throw new IllegalStateException("You cannot delete results for another teacher’s subject");
        }

        resultRepository.delete(result);
    }
}
