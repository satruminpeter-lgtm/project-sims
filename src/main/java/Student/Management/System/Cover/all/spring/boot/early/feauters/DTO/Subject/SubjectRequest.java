package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubjectRequest {
    @NotBlank(message = "Subject name is required") private String name;
    @NotBlank(message = "Subject code is required") private String code;
    @NotNull(message = "Course ID is required") private Long courseId;
    private Long teacherId; // optional

}
