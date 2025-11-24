package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgetPasswordRequest {
    private String email;
    @NotBlank(message = "full name is required")
    private String fullName;
    @NotBlank(message = "course is required for student ")
    private String courseName;
    @NotBlank(message = "department is required for teacher and head ")
    private String departmentName;



}
