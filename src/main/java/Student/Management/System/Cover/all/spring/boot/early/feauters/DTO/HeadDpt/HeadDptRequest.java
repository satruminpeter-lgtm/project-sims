package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeadDptRequest {
    @NotBlank
    private String firstName;
    @NotBlank private String lastName;
    @NotBlank @Email
    private String email;
    @NotNull
    private Gender gender;
    @NotNull private Long departmentId;


}
