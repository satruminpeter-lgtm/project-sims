package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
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
@Table(name = "students",
        indexes = {
                //@Index(name = "idx_student_reg", columnList = "registrationNumber", unique = true),
                @Index(name = "idx_student_name", columnList = "firstName, lastName")
        }
)
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false,name = "firstName")
    private String firstName;
    @Column(nullable = false,name = "lastName")
    private String lastName;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,name = "gender")
    private Gender gender;
    public String getFullName(){
        return firstName+" "+lastName;
    }


    @OneToOne(fetch = FetchType.LAZY,cascade = {CascadeType.PERSIST,CascadeType.MERGE},orphanRemoval = true)
    @JoinColumn(name="user_id",referencedColumnName = "id",unique = true)
    private User user;
    //relation to subject-many student->many subjects

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_subject",
            joinColumns=@JoinColumn(name = "student_id"),
            inverseJoinColumns=@JoinColumn(name = "subject_id")
    )
    private Set<Subject> subjects=new HashSet<>();

    //relation to result one student->many result

    @Builder.Default
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Result> results = new ArrayList<>();

    //many student one department

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    //many student to one course
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id",referencedColumnName = "id")
    private Course course;




}
