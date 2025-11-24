package Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Student;


import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Results.ResultsResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Subject.SubjectResponse;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Gender;
import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentResponse {
    private String fullName;
    private String email;
    private Gender gender;
    private String departmentName;
    private String courseName;
    private List<SubjectResponse> subjects;
    private List<ResultsResponse> results;

}
