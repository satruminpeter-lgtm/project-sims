package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminResponse {
    @NotNull private Long id;
    @NotBlank private String fullName;
    @NotBlank private Gender gender;
    @NotBlank private String email;
}
