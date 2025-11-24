package Student.Management.System.Cover.all.spring.boot.early.feauters.AppController;

import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin.AdminRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin.AdminResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Department.DepartmentRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Department.DepartmentResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt.HeadDptRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt.HeadDptResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentUpdateRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final HeadDptService headDptService;
    private final TeacherService teacherService;
    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final AdminService adminService;

    /*
    -----------------------admin register departments------
     */
    @PostMapping("/register/dpt")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentResponse> registerDpt(@Valid @RequestBody DepartmentRequest request){
        return ResponseEntity.ok(departmentService.createDpt(request));
    }
    @GetMapping("/read/dpt/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentResponse> displayDpt(@PathVariable Long id){
        return ResponseEntity.ok(departmentService.getDepartment(id));
    }
    @GetMapping("/all/dpt")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DepartmentResponse>> getAllDpt(){
        return ResponseEntity.ok(departmentService.getAllDpt());
    }
    @PutMapping("/update/dpt/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentResponse> updateDpt(@PathVariable Long id, @RequestBody DepartmentRequest request){
        return ResponseEntity.ok(departmentService.updateDepartment(id,request));
    }
    @DeleteMapping("/delete/dpt/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteDpt(@PathVariable Long id,@RequestParam(defaultValue = "false") boolean forcedDelete){
        String msg=departmentService.deleteDepartment(id, forcedDelete);
        return ResponseEntity.ok(msg);
    }


    //----------------Admin Register HOD-------
    @PostMapping("/register/hod/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HeadDptResponse> registerHod(@Valid @RequestBody HeadDptRequest request){
        return ResponseEntity.ok(headDptService.createdHeadDpt(request));
    }
    @GetMapping("/read/hod/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HeadDptResponse> readHod(@PathVariable Long id, @RequestParam(required = false) String name){
        return ResponseEntity.ok(headDptService.getHead(id,name));
    }

    @GetMapping("/read/all/hod")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<HeadDptResponse>> getAllHod(){
        return ResponseEntity.ok(headDptService.getAllHeads());
    }

    @PutMapping("/update/hod/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HeadDptResponse> updateHod(@PathVariable Long id,@RequestBody HeadDptRequest request){
        return ResponseEntity.ok(headDptService.updateHeads(id,request));
    }

    @DeleteMapping("/delete/hod/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteHod(@PathVariable Long id){
        return ResponseEntity.ok(headDptService.deleteHead(id));
    }

    //----------------Admin Register Teacher-------
    @PostMapping("/register/teacher/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeacherResponse> registerTeacher(@Valid @RequestBody TeacherRequest request){
        return ResponseEntity.ok(teacherService.createTeacher(request));
    }
    @GetMapping("/read/teacher/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeacherResponse> readTeacher(@PathVariable Long id, @RequestParam(required = false) String name){
        return ResponseEntity.ok(teacherService.getTeacher(id,name));
    }
    @GetMapping("/read/all/teacher")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TeacherResponse>> getAllTeacher(){
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }
    @PutMapping("/update/teacher/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeacherResponse> updateTeacher(@PathVariable Long id,@RequestBody TeacherRequest request){
        return ResponseEntity.ok(teacherService.updateTeacher(id,request));
    }
    @DeleteMapping("/delete/teacher/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteTeacher(@PathVariable Long id){
        return ResponseEntity.ok(teacherService.deleteTeacher(id));
    }


    //----------------Admin Register Students-------
    @PostMapping("/register/student/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> registerStudent(@Valid @RequestBody StudentRequest request){
        System.out.print("Student was registered successfully");
        return ResponseEntity.ok(studentService.createStudent(request));
    }
    @GetMapping("/read/student/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> readStudent(@PathVariable Long id, @RequestParam(required = false) String name ,
                                                       @RequestParam(required = false) String Lname){
        return ResponseEntity.ok(studentService.getStudent(id,name,Lname));
    }
    @GetMapping("/read/all/student")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StudentResponse>> getAllStudent(){
        return ResponseEntity.ok(studentService.getAllStudents());
    }
    @PutMapping("/update/student/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long id, @RequestBody StudentRequest request){
        return ResponseEntity.ok(studentService.updateStudent(id,request));
    }
    @DeleteMapping("/delete/student/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id){
        return ResponseEntity.ok(studentService.deleteStudent(id));
    }



    //----------------Admin Register admin-------
    @PostMapping("/register/admin/")
    public ResponseEntity<AdminResponse> registerAdmin(@Valid @RequestBody AdminRequest request){
        return ResponseEntity.ok(adminService.createAdmin(request));
    }
    @GetMapping("/read/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminResponse> readStudent(@PathVariable Long id){
        return ResponseEntity.ok(adminService.getAdmin(id));
    }
    @GetMapping("/read/all/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminResponse>> getAllAdmin(){
        return ResponseEntity.ok(adminService.getAllAdmin());
    }
    @PutMapping("/update/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminResponse> updateAdmin(@PathVariable Long id,@RequestBody AdminRequest request){
        return ResponseEntity.ok(adminService.updateAdmin(id,request));
    }
    @DeleteMapping("/delete/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteAdmin(@PathVariable Long id){
        return ResponseEntity.ok(adminService.deleteAdmin(id));
    }

    //handle student account e.g confirm new password when forgotten
    //--approve user password reset
    @PutMapping("/approve/password-reset/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> approvePasswordReset(@PathVariable Long userId){
        return ResponseEntity.ok(adminService.approvePassword(userId));
    }
    //----reject user password reset
    @PutMapping("/reject/password-reset/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> rejectPasswordReset(@PathVariable Long userId){
        return ResponseEntity.ok(adminService.rejectPasswordReset(userId));
    }
}
/*
eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6WyJST0xFX0FETUlOIl0sInN1YiI6Im1uYXphcmV0aW15c3RyeTEyQGdtYWlsLmNvbSIsImlhdCI6MTc2MzQ4ODEzMSwiZXhwIjoxNzYzNDk4OTMxfQ.mq4_b1I1cBGOohT_28tBaUmdJdU8uWhsNZ9CUw5oQaY
 */