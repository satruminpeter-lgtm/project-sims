package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
    @NotBlank @Email(message = "username or email is required for login")
    private String email;
    @NotBlank(message = "correct password is required") private String password;

}
