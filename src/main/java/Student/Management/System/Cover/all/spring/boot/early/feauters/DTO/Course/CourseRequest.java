package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Course;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseRequest {
    @NotBlank
    private String name;
    @NotBlank private String code;
    @NotNull(message = "Department ID is required")
    private Long departmentId;
}
