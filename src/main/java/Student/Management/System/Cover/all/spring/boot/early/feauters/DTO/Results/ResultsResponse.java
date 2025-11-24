package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultsResponse {
    private Long id;
    private Double marks;
    private String subjectName;
    private String teacherName;

}
