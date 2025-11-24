package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Teacher;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherRequest {
    @NotBlank
    private String firstName;
    @NotBlank private String lastName;
    @NotBlank @Email private String email;
    @NotNull private Gender gender;
    @NotNull private Long departmentId;
    private List<Long> subjectIds;

}
