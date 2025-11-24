package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student.StudentResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Student.*;


@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final EmailService emailService;


    //========CRUD====
    /*
    Creating Student
     */
    public StudentResponse createStudent(StudentRequest dto){
        //check if student already exist
        if (userRepository.existsByEmail(dto.getEmail())){
            throw new IllegalStateException("Student already registered with email: " + dto.getEmail());
        }
        //check role
        Role roleStudent=roleRepository.findByName("ROLE_STUDENT")
                .orElseThrow(()->new IllegalStateException("Student role is missing"));
        //generate temporary password
        String tempPassword= UUID.randomUUID().toString().substring(0,5);
        //register user info
        User user = User.builder()
                .email(dto.getEmail())
                .password(encoder.encode(tempPassword))
                .roles(Set.of(roleStudent))
                .enabled(true)
                .tempPassword(true)
                .tempPasswordExpiry(LocalDateTime.now().plusDays(3))
                .build();

        //info specific to student class
        Department department=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()->new IllegalStateException("Department not found"));
        Course course=courseRepository.findById(dto.getCourseId())
                .orElseThrow(()->new IllegalStateException("Course does not exist"));
        Set<Subject> subjectFromCourse=new HashSet<>(course.getSubjects());

        Student student= builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .gender(dto.getGender())
                .department(department)
                .course(course)
                .subjects(subjectFromCourse)
                .user(user)
                .build();
        studentRepository.save(student);
        //maintain inverse side of many to many (subject.student) for in memory consistency
        for (Subject s:subjectFromCourse){
            s.getStudents().add(student);
        }
        emailService.sendTemporaryPassword(dto.getEmail(),tempPassword);
        return new StudentResponse(
                student.getFullName(),
                user.getEmail(),
                student.getGender(),
                student.getDepartment().getName(),
                student.getCourse().getName(),
                student.getSubjects().stream()
                        .map(s -> new SubjectResponse(
                                s.getId(),
                                s.getName(),
                                s.getCode(),
                                s.getCourse().getName(),
                                s.getTeacher()!=null? s.getTeacher().getFullName():null
                                ))
                        .collect(Collectors.toList()),
                student.getResults().stream()
                        .map(r -> new ResultsResponse(
                                r.getId(),
                                r.getMarks(),
                                r.getSubject().getName(),
                                r.getSubject().getTeacher().getFullName()
                        ))
                        .collect(Collectors.toList())
        );

    }

      /*
    Reading Student
     */
      @Transactional(readOnly = true)
      public List<StudentResponse > getAllStudents() {
          return  studentRepository.findAll()
                  .stream()
                  .map(student -> {

                      List<SubjectResponse> subjects = student.getSubjects()
                              .stream()
                              .map(sub -> new SubjectResponse(null, sub.getName(), sub.getCode(), null, null))
                              .toList();

                      List<ResultsResponse> results = student.getResults()
                              .stream()
                              .map(result -> new ResultsResponse(
                                      result.getId(),
                                      result.getMarks(),
                                      result.getSubject().getName(),
                                      result.getTeacher().getFullName()
                              ))
                              .toList();

                      return new StudentResponse(
                              student.getFullName(),
                              student.getUser().getEmail(),
                              student.getGender(),
                              student.getDepartment().getName(),
                              student.getCourse().getName(),
                              subjects,
                              results
                      );
                  }).toList();
      }

      //read only one student
    @Transactional(readOnly = true)
    public StudentResponse getStudent(Long id,String firstName,String lastName) {
        Student student ;
        if (id != null) {
            student = studentRepository.findById(id)
                    .orElseThrow(() -> new IllegalStateException("Student not found"));
        } else if (firstName != null&& lastName !=null) {
             student = studentRepository.findByFirstNameAndLastNameIgnoreCase(firstName, lastName)
                    .orElseThrow(() -> new IllegalStateException("Student write first name and last name"));
        } else {
            throw new IllegalArgumentException("Either ID or Name must be provided");
        }


        List<SubjectResponse> subjects = student.getSubjects()
                .stream()
                .map(subject -> new SubjectResponse(
                        subject.getId(),
                        subject.getName(),
                        subject.getCode(),
                        subject.getCourse().getName(),  // courseName optional
                        subject.getTeacher() !=null? subject.getTeacher().getFullName():null  // teacherName optional
                ))
                .toList();

        List<ResultsResponse> results = student.getResults()
                .stream()
                .map(result -> new ResultsResponse(
                        null,
                        result.getMarks(),
                        result.getSubject().getName(),
                        result.getTeacher().getFullName()
                ))
                .toList();

        return new StudentResponse(
                student.getFullName(),
                student.getUser().getEmail(),
                student.getGender(),
                student.getDepartment().getName(),
                student.getCourse().getName(),
                subjects,
                results
        );
    }
      /*----------------------------------UpdatingStudent----------------------------*/

    @Transactional
    public StudentResponse updateStudent(Long id,StudentRequest dto){
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Student not found"));

        Department department=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()-> new IllegalStateException("Department not found"));
        Course course=courseRepository.findById(dto.getCourseId())
                .orElseThrow(()->new IllegalStateException("course not found"));
        Set<Subject> subjectsFromCourse=new HashSet<>(course.getSubjects());

        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setGender(dto.getGender());
        student.setDepartment(department);
        student.setCourse(course);
        student.setSubjects(subjectsFromCourse);

        User user=student.getUser();
        if (dto.getEmail() != null && user != null) {
            boolean emailExists = userRepository.existsByEmail(dto.getEmail());
            if (emailExists && !user.getEmail().equalsIgnoreCase(dto.getEmail())) {
                throw new IllegalStateException("Email already in use");
            }
            user.setEmail(dto.getEmail());
        }


        Student updatedStudent=studentRepository.save(student);
        List<SubjectResponse> subjects = updatedStudent.getSubjects()
                .stream()
                .map(sub -> new SubjectResponse(
                        sub.getId(),
                        sub.getName(),
                        sub.getCode(),
                        sub.getCourse() != null ? sub.getCourse().getName() : null,
                        sub.getTeacher() != null ? sub.getTeacher().getFullName() : null
                ))
                .toList();

        List<ResultsResponse> results = updatedStudent.getResults()
                .stream()
                .map(r -> new ResultsResponse(
                        r.getId(),
                        r.getMarks(),
                        r.getSubject() != null ? r.getSubject().getName() : null,
                        r.getTeacher() != null ? r.getTeacher().getFullName() : null
                ))
                .toList();

        return new StudentResponse(
                updatedStudent.getFullName(),
                updatedStudent.getUser() != null ? updatedStudent.getUser().getEmail() : null,
                updatedStudent.getGender(),
                updatedStudent.getDepartment() != null ? updatedStudent.getDepartment().getName() : null,
                updatedStudent.getCourse() != null ? updatedStudent.getCourse().getName() : null,
                subjects,
                results
        );
    }

      /*------------------------- Deleting Student-------------------------- */
    public String deleteStudent(Long id){
        Student student=studentRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Student not found"));
        //delete user after deleting student
        User user=student.getUser();
        studentRepository.delete(student);
        //remove user if cascade fail
        if (user !=null && userRepository.existsById(user.getId())){
            userRepository.deleteById(user.getId());
        }
        return "Student deleted successfully";
    }

}
