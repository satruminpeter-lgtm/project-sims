package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher.TeacherResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherService {
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final EmailService emailService;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final SubjectRepository subjectRepository;
    private final PasswordEncoder encoder;


    /*--------------CRUD-------OPERATION----*/
    public TeacherResponse createTeacher(TeacherRequest dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalStateException("The same teacher with the same account exist");
        }

        Role rolesTeacher = roleRepository.findByName("ROLE_TEACHER")
                .orElseThrow(() -> new IllegalStateException("Teacher role is missing"));

        String tempPassword = UUID.randomUUID().toString().substring(0, 5);

        User user = User.builder()
                .email(dto.getEmail())
                .password(encoder.encode(tempPassword))
                .roles(Set.of(rolesTeacher))
                .enabled(true)
                .tempPassword(true)
                .tempPasswordExpiry(LocalDateTime.now().plusDays(3))
                .build();

        Department dpt = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalStateException("department not found"));

        Teacher teacher = Teacher.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .gender(dto.getGender())
                .department(dpt)
                .user(user)
                .subjects(new ArrayList<>())
                .build();

        if (dto.getSubjectIds() != null && !dto.getSubjectIds().isEmpty()) {
            List<Subject> subjects = subjectRepository.findAllById(dto.getSubjectIds());
            for (Subject subject : subjects) {
                teacher.addSubject(subject); // uses helper method
            }
        }

        // ONLY SAVE TEACHER — cascade will save subjects
        Teacher saved = teacherRepository.save(teacher);

        emailService.sendTemporaryPassword(dto.getEmail(), tempPassword);

        return new TeacherResponse(
                saved.getFullName(),
                saved.getUser().getEmail(),
                saved.getGender(),
                saved.getDepartment().getName(),
                saved.getSubjects().stream()
                        .map(subject -> new SubjectResponse(
                                subject.getId(),
                                subject.getName(),
                                subject.getCode(),
                                subject.getCourse().getName(),
                                subject.getTeacher().getFullName()
                        )).toList()
        );
    }



    /*--------------READING---------TEACHER-----------*/
    @Transactional(readOnly = true)
    public List<TeacherResponse> getAllTeachers() {
        List<Teacher> teachers = teacherRepository.findAll();

        return teachers.stream()
                .map(t -> {
                    List<SubjectResponse> subjects = t.getSubjects()
                            .stream()
                            .map(subject -> new SubjectResponse(
                                    null,
                                    subject.getName(),
                                    subject.getCode(),
                                    null,
                                    null
                            ))
                            .toList();

                    return new TeacherResponse(
                            t.getFullName(),
                            t.getUser().getEmail(),
                            t.getGender(),
                            t.getDepartment() != null ? t.getDepartment().getName() : null,
                            subjects
                    );
                })
                .toList();
    }

    //read one teacher
    @Transactional(readOnly = true)
    public TeacherResponse getTeacher(Long id,String name){
        Teacher teacher;
        if(id !=null ){
            teacher=teacherRepository.findById(id)
                    .orElseThrow(()->new IllegalStateException("Teacher not found"));
        } else if (name !=null) {
            teacher=teacherRepository.findByFullName(name)
                    .orElseThrow(()->new IllegalStateException("Teacher does not found"));

        }else {
            throw new IllegalArgumentException("Either ID or Name must be provided");
        }
        List<SubjectResponse> subjects=teacher.getSubjects()
                .stream()
                .map(subject -> new SubjectResponse(
                        null,
                        subject.getName(),
                        subject.getCode(),
                        subject.getCourse().getName(),
                        null
                ))
                .toList();
        return new TeacherResponse(
                teacher.getFullName(),
                teacher.getUser().getEmail(),
                teacher.getGender(),
                teacher.getDepartment() !=null? teacher.getDepartment().getName():null,
                subjects

        );
    }
    /*--------------UPDATING---------TEACHER-------OPERATION----*/
    @Transactional
    public TeacherResponse updateTeacher(Long id,TeacherRequest dto){

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Teacher not found"));

        Department dpt = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalStateException("Department not found"));

        // 1. Update basic info
        teacher.setFirstName(dto.getFirstName());
        teacher.setLastName(dto.getLastName());
        teacher.setGender(dto.getGender());
        teacher.setDepartment(dpt);

        // 2. Update user email (correct logic)
        User user = teacher.getUser();
        if (user != null) {
            boolean emailExists = userRepository.existsByEmail(dto.getEmail());

            if (emailExists && !user.getEmail().equalsIgnoreCase(dto.getEmail())) {
                throw new IllegalStateException("Email already used by another account");
            }

            user.setEmail(dto.getEmail());
        }

        // 3. Update subjects
        if (dto.getSubjectIds() != null) {

            // Remove old subjects
            for (Subject old : teacher.getSubjects()) {
                old.setTeacher(null);
            }

            teacher.getSubjects().clear();

            // Load new subjects
            List<Subject> newSubjects = subjectRepository.findAllById(dto.getSubjectIds());

            for (Subject subject : newSubjects) {
                subject.setTeacher(teacher);          // link subject → teacher
                teacher.getSubjects().add(subject);   // link teacher → subject
            }
        }

        teacherRepository.save(teacher);

        // 4. Map response
        List<SubjectResponse> subjectResponses = teacher.getSubjects()
                .stream()
                .map(s -> new SubjectResponse(
                        s.getId(),
                        s.getName(),
                        s.getCode(),
                        s.getCourse().getName(),
                        s.getTeacher().getFullName()
                ))
                .toList();

        return new TeacherResponse(
                teacher.getFullName(),
                teacher.getUser().getEmail(),
                teacher.getGender(),
                teacher.getDepartment() !=null? teacher.getDepartment().getName():null,
                subjectResponses
        );
    }

    /*--------------DELETING---------TEACHER-------OPERATION----*/
    public String deleteTeacher(Long id){
        Teacher teacher=teacherRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("teacher not found"));
        User user=teacher.getUser();
        teacherRepository.delete(teacher);
        //if user still exist
        if (user !=null && userRepository.existsById(user.getId())){
            userRepository.deleteById(user.getId());
        }
      return "Teacher is now successfully deleted";
    }
}
