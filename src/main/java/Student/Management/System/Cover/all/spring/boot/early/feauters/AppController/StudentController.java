package Student.Management.System.Cover.all.spring.boot.early.feauters.AppController;

import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.ResultService;
import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.StudentService;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
    private final StudentService studentService;
    private final ResultService resultService;

    //read his info
    @GetMapping("/read/info/{id}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable Long id,
                                                      @RequestParam(required = false) String firstName,
                                                      @RequestParam(required = false) String lastName) {
        return ResponseEntity.ok(studentService.getStudent(id, firstName, lastName));
    }

    //check result of his specific subject he enrolled
    @GetMapping("/read/result/{studentId}")
    public ResponseEntity<List<ResultsResponse>> getStudentResults(@PathVariable Long studentId) {
        return ResponseEntity.ok(resultService.getResultsByStudent(studentId));
    }

}
