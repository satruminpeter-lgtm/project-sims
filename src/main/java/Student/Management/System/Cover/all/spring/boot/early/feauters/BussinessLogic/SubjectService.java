package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Course;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Subject;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Teacher;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.CourseRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.SubjectRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.TeacherRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.SecurityBond.DepartmentSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubjectService {
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final DepartmentSecurity departmentSecurity;

    //-----------create subject--------------------------
    public SubjectResponse createSubject(SubjectRequest dto){
        Course course=courseRepository.findById(dto.getCourseId())
                .orElseThrow(()->new IllegalStateException("Course not found"));

        //Allow HOD to create ONLY if the course belongs to their department
        Long hodDeptId=departmentSecurity.getLoggedInHodDepartment();
        departmentSecurity.ensureSameDepartment(hodDeptId,course.getDepartment().getId());

        Subject subject= Subject.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .course(course)
                .build();

        //optional teacher assignment
        if (dto.getTeacherId() !=null){
            Teacher teacher=teacherRepository.findById(dto.getTeacherId())
                    .orElseThrow(()->new IllegalStateException("Teacher does not exist"));

            //set owning side(subject)
            subject.setTeacher(teacher);
            //maintain inverse side(teacher.subjects) so DTOs that read teacher
            teacher.getSubjects().add(subject);

        }
      subjectRepository.save(subject);

        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getCourse().getName(),
                subject.getTeacher() !=null? subject.getTeacher().getFullName():null
        );

    }
    //-----read----- all----subjects----
    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllSubjects(){

        Long hodDeptId = departmentSecurity.getLoggedInHodDepartment();

        return subjectRepository.findAll().stream()
                .filter(subject -> subject.getCourse().getDepartment().getId()==hodDeptId)
                .map(subject -> new SubjectResponse(
                        subject.getId(),
                        subject.getName(),
                        subject.getCode(),
                        subject.getCourse().getName(),
                        subject.getTeacher() !=null? subject.getTeacher().getFullName():null
                ))
                .toList();
    }

    // ------------------ READ ONE -------------------
    @Transactional(readOnly = true)
    public SubjectResponse getSubject(Long id){
        Subject subject=subjectRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,"Subject not found"
                ));

        Long hodDeptId = departmentSecurity.getLoggedInHodDepartment();
        Long subjectDeptId = subject.getCourse().getDepartment().getId();

        departmentSecurity.ensureSameDepartment(hodDeptId, subjectDeptId);
        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getCourse().getName(),
                subject.getTeacher() !=null?subject.getTeacher().getFullName():null
        );
    }


    //====---=-==-=--===================update subject-----
    public SubjectResponse updateSubject(Long id,SubjectRequest dto){
        Subject subject=subjectRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("subject not exist"));

        Long hodDeptId=departmentSecurity.getLoggedInHodDepartment();
        Long subjectDeptId=subject.getCourse().getDepartment().getId();

        departmentSecurity.ensureSameDepartment(hodDeptId,subjectDeptId);

        Course course=courseRepository.findById(dto.getCourseId())
                .orElseThrow(()->new IllegalStateException("course not found"));

        subject.setName(dto.getName());
        subject.setCode(dto.getCode());
        subject.setCourse(course);

        if (dto.getTeacherId() !=null){
            Teacher teacher=teacherRepository.findById(dto.getTeacherId())
                    .orElseThrow(()->new IllegalStateException("Teacher not found"));

            subject.setTeacher(teacher);
            teacher.getSubjects().add(subject);
        }

        subjectRepository.save(subject);

        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getCourse().getName(),
                subject.getTeacher() !=null?subject.getTeacher().getFullName():null
        );
    }

    //delete subject
    public String deleteSubject(Long id){
        Subject subject=subjectRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Subject not exist"));

        Long hodDeptId = departmentSecurity.getLoggedInHodDepartment();
        Long subjectDeptId = subject.getCourse().getDepartment().getId();

        departmentSecurity.ensureSameDepartment(hodDeptId, subjectDeptId);

        subjectRepository.delete(subject);

        return "Subject Successfully deleted";
    }
}
