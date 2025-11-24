package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StudentUpdateRequest {
    private String firstName;
    private String lastName;
    private String email;
    private Gender gender;
    private Long departmentId;
    private Long courseId;
}
