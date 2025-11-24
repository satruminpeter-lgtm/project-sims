package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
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
@Table(name = "teachers",
indexes = @Index(name = "idx_teacher_name",columnList = "first_name,last_name"))
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First name is required")
    @Column(nullable = false,length = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(nullable = false,length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    public String getFullName(){
        return firstName+" "+lastName;
    }


    /**
     * One-to-One link to User account.
     * CascadeType.ALL means deleting a teacher will also delete its linked user account.
     * OrphanRemoval=true ensures no orphan User remains when Teacher is deleted.
     *
     * Note: FetchType.LAZY avoids loading user details unless explicitly needed.
     */
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id", referencedColumnName = "id", unique = true)
    private User user;


    @Builder.Default
    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Subject> subjects = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Result> results = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    /*
    Helper Methods
     */
    public void addSubject(Subject subject){
        subjects.add(subject);
        subject.setTeacher(this);
    }
    public void removeSubject(Subject subject){
        subjects.remove(subject);
        subject.setTeacher(this);
    }

    public void addResult(Result result){
        results.add(result);
        result.setTeacher(this);
    }
    public void removeResult(Result result){
        results.add(result);
        result.setTeacher(null);
    }

}
