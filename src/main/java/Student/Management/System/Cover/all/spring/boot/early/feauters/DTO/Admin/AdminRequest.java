package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminRequest {
    @NotBlank private String email;
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @NotNull(message = "Gender is required") private Gender gender;


}
