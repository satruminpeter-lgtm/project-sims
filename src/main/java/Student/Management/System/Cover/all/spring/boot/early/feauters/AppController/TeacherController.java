package Student.Management.System.Cover.all.spring.boot.early.feauters.AppController;

import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.ResultService;
import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.TeacherService;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {
    private final TeacherService teacherService;
    private final ResultService resultService;

    //teacher check his info
    @GetMapping("/info/{id}")
    public ResponseEntity<TeacherResponse> getTeacher(@PathVariable Long id,@RequestParam(required = false) String name){
        return ResponseEntity.ok(teacherService.getTeacher(id, name));
    }
    //teacher update his info
    @PutMapping("/update/{id}")
    public ResponseEntity<TeacherResponse> teacherUpdate(@PathVariable Long id, @RequestBody TeacherRequest request){
        return ResponseEntity.ok(teacherService.updateTeacher(id, request));
    }
    //add marks for student
    @PostMapping("/add/marks")
    public ResponseEntity<ResultsResponse> addResult(@Valid @RequestBody ResultsRequest request){
        return ResponseEntity.ok(resultService.createResult(request));
    }
    //see all results
    @GetMapping("/result/info")
    public ResponseEntity<List<ResultsResponse>> getResult(){
        return ResponseEntity.ok(resultService.getAllResults());
    }

    @GetMapping("/teacher/{teacherId}/subject/{subjectId}/results")
    public ResponseEntity<List<ResultsResponse>> getResultsForTeacherBySubject(
            @PathVariable Long teacherId,
            @PathVariable Long subjectId
    ) {
        return ResponseEntity.ok(resultService.getResultsForTeacherBySubject(teacherId, subjectId));
    }

    //update result
    @PutMapping("/update/Result{id}")
    public ResponseEntity<ResultsResponse> resultUpdate(@PathVariable Long id,@RequestBody ResultsRequest request){
        return ResponseEntity.ok(resultService.updateResult(id,request));
    }
    //delete marks
    @DeleteMapping("/delete/result/{id}")
    public ResponseEntity<String> deleteResults(@PathVariable Long id,@PathVariable Long teacherId){
        resultService.deleteResults(id,teacherId);
        return ResponseEntity.ok("Result successfully deleted");
    }
}
