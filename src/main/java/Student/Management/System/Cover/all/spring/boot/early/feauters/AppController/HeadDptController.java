package Student.Management.System.Cover.all.spring.boot.early.feauters.AppController;

import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Course.CourseRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt.HeadDptRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Subject;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/head")
@RequiredArgsConstructor
@PreAuthorize("hasRole('HOD')")
public class HeadDptController {
    private final HeadDptService headDptService;
    private final CourseService courseService;
    private final TeacherService teacherService;
    private final StudentService studentService;
    private final SubjectService subjectService;
    //display his info
    @GetMapping("/info/{id}")
    public ResponseEntity<?> headInfo(@PathVariable Long id,@RequestParam(required = false) String name){
        return ResponseEntity.ok(headDptService.getHead(id,name));
    }
    //update head of dpt info
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateHeadInfo(@PathVariable Long id, @RequestBody HeadDptRequest request){
        return ResponseEntity.ok(headDptService.updateHeads(id,request));
    }


    /*
    ------------------------------Course------------------------------------
     */
    //---------------------HOD register course---------
    @PostMapping("/create/course")
    public ResponseEntity<?> courseCreate(@Valid @RequestBody CourseRequest request){
        return ResponseEntity.ok(courseService.createCourse(request));
    }

    //-------HOD display course list--------------
    @GetMapping("/course/list")
    public ResponseEntity<?> readAllCourse(){
        return ResponseEntity.ok(courseService.getAllCourse());
    }

    //-----------------------HOD------------check one specific course
    @GetMapping("/course/one/{id}")
    public ResponseEntity<?> readOneCourse(@PathVariable Long id){
        return ResponseEntity.ok(courseService.getCourse(id));
    }

    //----------------------HoD---------------update course info
    @PutMapping("/update/course/{id}")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<?> updateCourse(@PathVariable Long id,@RequestBody CourseRequest request){
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }
    //--------------------HOD------------delete course
    @DeleteMapping("/delete/course/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id){
        return ResponseEntity.ok(courseService.deleteCourse(id));
    }

    /*
    ------------------------------Teacher------------------------------------
     */

    //display teacher info
    @GetMapping("/teachers/List")
    public ResponseEntity<?> teachersList(){
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }
    //display teacher info
    @GetMapping("/teacher/info")
    public ResponseEntity<?> teacherInfo(@PathVariable Long id,String name){
        return ResponseEntity.ok(teacherService.getTeacher(id,name));
    }
    //update teacher info
    @PutMapping("/update/teacher/{id}")
    public ResponseEntity<?> updateTeacher(@PathVariable Long id,TeacherRequest request){
        return ResponseEntity.ok(teacherService.updateTeacher(id,request));
    }
    //delete teacher
    @DeleteMapping("/delete/teacher/{id}")
    public ResponseEntity<?> removeTeacher(@PathVariable Long id){
        return ResponseEntity.ok(teacherService.deleteTeacher(id));
    }

    //check student info
    @GetMapping("/student/all")
    public ResponseEntity<?> studentList(){
        return ResponseEntity.ok(studentService.getAllStudents());
    }
    @GetMapping("/student/List")
    public ResponseEntity<?> studentInfo(@PathVariable Long id,String fName,String lName){
        return ResponseEntity.ok(studentService.getStudent(id,fName,lName));
    }
    //update student info
    @PutMapping("/update/student/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id,@RequestBody StudentRequest request){
        return ResponseEntity.ok(studentService.updateStudent(id,request));
    }
    //delete student account
    @DeleteMapping("/delete/student/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id){
        return ResponseEntity.ok(studentService.deleteStudent(id));
    }


    //----HOD -----register subjects
    @PostMapping("/register/subject")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<SubjectResponse> registerSubject(@Valid @RequestBody SubjectRequest request){
        return ResponseEntity.ok(subjectService.createSubject(request));
    }
    
    @GetMapping("/read/subject/{id}")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<SubjectResponse> readSubject(@PathVariable Long id){
        return ResponseEntity.ok(subjectService.getSubject(id));
    }
    
    @GetMapping("/read/all/subject")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<List<SubjectResponse>> readAllSubject(){
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }
    @PutMapping("/update/subject/{id}")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<SubjectResponse> updateSubject(@PathVariable Long id,@RequestBody SubjectRequest request){
        return ResponseEntity.ok(subjectService.updateSubject(id,request));
    }
    @DeleteMapping("/delete/subject/{id}")
    @PreAuthorize("hasRole('HOD')")
    public ResponseEntity<String> deleteSubject(@PathVariable Long id){
        return ResponseEntity.ok(subjectService.deleteSubject(id));
    }
}
