package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Course.CourseRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Course.CourseResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Course;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Department;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.CourseRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {
    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;

    public CourseResponse createCourse(CourseRequest dto){
        if (dto.getName()==null || dto.getCode()==null){
            throw new IllegalStateException("name, code or department id is required");
        }
        if (courseRepository.existsByName(dto.getName()) || courseRepository.existsByCode(dto.getCode())) {
            throw new IllegalStateException("Course already exists with same name or code");
        }
        Department department=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()->new IllegalStateException("department not exist"));

        Course c = Course.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .department(department)
                .createdAt(LocalDateTime.now())
                .build();
        Course d = courseRepository.save(c);


        return new CourseResponse(
                d.getId(),
                d.getName(),
                d.getCode()
//                d.getDescription()

        );
    }

    //-----------------------------------read all course
    public List<CourseResponse> getAllCourse(){
        return courseRepository.findAll()
                .stream()
                .map(course -> new CourseResponse(
                        course.getId(),
                        course.getName(),
                        course.getCode()
//                        course.getDepartments()
                ))
                .toList();
    }
    //----------------------------------read one course----------------------
    public CourseResponse getCourse(Long id){
        Course course=courseRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Course not found"));

       return new CourseResponse(
               course.getId(),
               course.getName(),
               course.getCode()
       );
    }

    //--------------------------------update--------------------
    public CourseResponse updateCourse(Long id,CourseRequest dto){
        Course course=courseRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("course not found"));
        // Only check if code changed
        if (!course.getCode().equalsIgnoreCase(dto.getCode())) {
            boolean existCode = courseRepository.existsByCodeAndIdNot(dto.getCode(),id);
            if (existCode) {
                throw new IllegalStateException("Course code already exists");
            }
            course.setCode(dto.getCode());
        }

        // Only check if name changed
        if (!course.getName().equalsIgnoreCase(dto.getName())) {
            boolean existName = courseRepository.existsByNameAndIdNot(dto.getName(),id);
            if (existName) {
                throw new IllegalStateException("Course name already exists");
            }
            course.setName(dto.getName());
        }

        Department dtp=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()->new IllegalStateException("Department not found"));

        course.setUpdatedAt(LocalDateTime.now());
        course.setDepartment(dtp);
        Course updated=courseRepository.save(course);
        return new CourseResponse(
                updated.getId(),
                updated.getName(),
                updated.getCode()
        );

    }

    //-----------------delete------------------------
    public String deleteCourse(Long id){
        Course course=courseRepository.findById(id).orElseThrow(()->new IllegalStateException("course not found"));

        courseRepository.delete(course);
         return "Course successfully deleted";
    }

    //------handle quickly respond of department in course
    public CourseResponse toRespond(CourseRequest dto){
        String dptName= dto.getDepartmentId()== null? null : dto.getName();

        return new CourseResponse(
                dto.getDepartmentId(),
                dto.getName(),
                dto.getCode()
        );
    }





}
