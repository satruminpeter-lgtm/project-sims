package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Department;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentRequest {
    @NotBlank private String name;
    @NotBlank private String code;
    @NotBlank
    private String description;
}
