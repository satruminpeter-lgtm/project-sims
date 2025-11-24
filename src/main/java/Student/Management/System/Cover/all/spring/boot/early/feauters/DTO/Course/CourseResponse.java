package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Course;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseResponse {
    @NotNull
    private Long id;
    @NotBlank
    private String name;
    @NotBlank private String code;
//    private String departmentName;
}
