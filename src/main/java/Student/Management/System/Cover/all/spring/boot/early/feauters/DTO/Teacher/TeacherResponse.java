package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import lombok.*;

import java.util.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherResponse {
    private String fullName;
    private String email;
    private Gender gender;
    private String departmentName;
    private List<SubjectResponse> subjectIds;


}
