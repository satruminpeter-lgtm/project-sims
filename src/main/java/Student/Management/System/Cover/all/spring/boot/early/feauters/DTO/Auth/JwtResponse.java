package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {
    private String token;
    private Long expiresIn;
    private String role;
    private String refreshToken;


}
