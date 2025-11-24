package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultsRequest {
    @NotNull private Long studentId;
    @NotNull private Long subjectId;
    @NotNull private Long courseId;
    @NotNull private Double marks;
}
