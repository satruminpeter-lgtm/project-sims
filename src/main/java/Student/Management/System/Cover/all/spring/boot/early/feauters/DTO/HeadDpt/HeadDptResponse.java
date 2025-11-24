package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeadDptResponse {
    private Long id;
    private String fullName;
//    private String firstName;
//    private String lastName;
    private String email;
    private Gender gender;
    private String departmentName;

}
