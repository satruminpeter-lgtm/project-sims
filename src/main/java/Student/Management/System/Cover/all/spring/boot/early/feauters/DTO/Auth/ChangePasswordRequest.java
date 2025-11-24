package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordRequest {
    @NotBlank(message = "Old password cannot be blank") private String oldPassword;
    @NotBlank(message = "New password cannot be blank") private String newPassword;
    @NotBlank(message = "Confirm password cannot be blank") private String confirmPassword;

}
