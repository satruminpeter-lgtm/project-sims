package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subjects",
        indexes = {
                @Index(name = "idx_subject_name", columnList = "name"),
                @Index(name = "idx_subject_code", columnList = "code")

        },
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_subject_code_per_course", columnNames = {"code", "course_id"})
        }

            )
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @NotBlank(message = "Subject name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Subject code is required")
    @Column(nullable = false, length = 50)
    private String code;


    /**
     * A subject has many results (grades or marks).
     * OrphanRemoval ensures that if a result is removed from the list,
     * it's also deleted from the database.
     */
    @Builder.Default
    @OneToMany(mappedBy = "subject", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Result> results = new ArrayList<>();


    /**
     * Many subjects can be taken by many students.
     * Owning side is the Student (who enrolls in the subject).
     * Hence, 'mappedBy = "subjects"' here.
     */
    @Builder.Default
    @ManyToMany(mappedBy = "subjects", fetch = FetchType.LAZY)
    private Set<Student> students = new HashSet<>();


    /**
     * Many subjects are taught by one teacher.
     * Teacher side owns subjects, so this is the inverse side.
     * FetchType.LAZY avoids loading teacher data unless requested.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    /**
     * Many subjects belong to one course.
     * A course manages multiple subjects.
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "course_id", referencedColumnName = "id", nullable = false)
    private Course course;
    /*
    Helper Method
     */
    public void addResult(Result result){
        results.add(result);
        result.setSubject(this);
    }
    public void removeResult(Result result){
        results.remove(result);
        result.setSubject(null);
    }
    public void addStudent(Student student){
        students.add(student);
        student.getSubjects().add(this);
    }
    public void removeStudent(Student student){
        students.remove(student);
        student.getSubjects().remove(this);
    }




}
