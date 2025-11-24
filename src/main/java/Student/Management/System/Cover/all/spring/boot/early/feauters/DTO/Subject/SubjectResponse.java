package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class SubjectResponse {
    private Long id;
    private String name;
    private String code;
    private String courseName;   // optional: for clarity in responses
    private String teacherName;  // optional: for clarity in responses


}
