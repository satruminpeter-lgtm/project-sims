package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Department.DepartmentRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Department.DepartmentResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Department;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final HeadDptRepository headDptRepository;

    public DepartmentResponse createDpt(DepartmentRequest dto){
//        if (departmentRepository.existsByName(dto.getName(dto.getName()))){
//            throw new IllegalStateException("Department already exist");
//        } else
        if (dto.getName() == null || dto.getCode() == null || dto.getDescription() == null) {
            throw new IllegalArgumentException("name, code, and description are required " +
                    "eg(Computer Science,cs2021), Department of computer science");
        }

        Department department= Department.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .description(dto.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        Department dpt=departmentRepository.save(department);

        return new DepartmentResponse(
                dpt.getId(),
                dpt.getName(),
                dpt.getCode(),
                dpt.getDescription()

        );

    }
    // read all department ---Display
    public List<DepartmentResponse>  getAllDpt(){
        return departmentRepository.findAll()
                .stream()
                .map(department -> new DepartmentResponse(
                        department.getId(),
                        department.getName(),
                        department.getCode(),
                        department.getDescription()
                ))
                .toList();

    }

    //read one department
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartment(Long id){
        Department dpt=departmentRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("Department not found"));
        return new DepartmentResponse(
                dpt.getId(),
                dpt.getName(),
                dpt.getCode(),
                dpt.getDescription()

        );
    }

    //----------------------------------update-------------------------------
    public DepartmentResponse updateDepartment(Long id,DepartmentRequest dto){
        Department dpt=departmentRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("Department not found"));

        dpt.setName(dto.getName());
        dpt.setCode(dto.getCode());
        dpt.setDescription(dto.getDescription());

        Department updated=departmentRepository.save(dpt);

        return new DepartmentResponse(
                updated.getId(),
                updated.getName(),
                updated.getCode(),
                updated.getDescription()

        );
    }

    //---------------------delete---------------
    public String deleteDepartment(Long id,boolean forcedDeleted){
        Department dpt=departmentRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("Department not found"));
        boolean hasStudents=dpt.getStudents().isEmpty();
        boolean hasTeachers=dpt.getTeachers().isEmpty();
        boolean hasHOD=dpt.getHeadDpt() !=null;

        if ((hasStudents||hasHOD||hasTeachers)&& forcedDeleted){
            return "Department has related students or courses. Use forceDelete=true to remove all.";
        }
        if (forcedDeleted){
            studentRepository.deleteAll();
            teacherRepository.deleteAll();
            headDptRepository.deleteAll();
        }

        departmentRepository.delete(dpt);
         return "Department deleted";
    }

}
