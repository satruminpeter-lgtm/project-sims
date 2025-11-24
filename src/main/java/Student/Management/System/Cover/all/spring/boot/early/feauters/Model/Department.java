package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import com.nimbusds.openid.connect.sdk.claims.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "department",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_department_code", columnNames = "code"),
                @UniqueConstraint(name = "uk_department_name", columnNames = "name")
        },
        indexes = {
                @Index(name = "idx_department_name", columnList = "name"),
                @Index(name = "idx_department_code", columnList = "code")
        }

            )
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    /** The department's display name, e.g., "Computer Science". */
    @Column(nullable = false, length = 100)
    private String name;
    /** Short unique department code, e.g., "CS" or "MATH". */
    @Column(nullable = false, length = 20)
    private String code;
    /** A clear explanation of what the department is responsible for. */
    @Column(nullable = false, length = 255)
    private String description;
    /** Tracks when this record was created or updated. */

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }


    // ---------------- RELATIONSHIPS ----------------
    /** One department has many teachers. */
    @Builder.Default
    @OneToMany(
            mappedBy = "department",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Teacher> teachers = new ArrayList<>();


    /** One department has many students. */
    @Builder.Default
    @OneToMany(
            mappedBy = "department",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Student> students = new ArrayList<>();

    /** One department offers many courses. */
    @Builder.Default
    @OneToMany(
            mappedBy = "department",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Course> courses = new ArrayList<>();

    /** One department is led by one Head of Department (HeadDpt). */
    @OneToOne(
            mappedBy = "department",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private HeadDpt headDpt;

    /** Many department is led by one Admin. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id",referencedColumnName = "id")
    private Admin admin;


    // ---------------- HELPER METHODS ----------------
    public void addTeacher(Teacher teacher) {
        teachers.add(teacher);
        teacher.setDepartment(this);
    }
    public void removeTeacher(Teacher teacher) {
        teachers.remove(teacher);
        teacher.setDepartment(null);
    }
    public void addStudent(Student student) {
        students.add(student);
        student.setDepartment(this);
    }
    public void removeStudent(Student student) {
        students.remove(student);
        student.setDepartment(null);
    }
    public void addCourse(Course course) {
        courses.add(course);
        course.setDepartment(this);
    }
    public void removeCourse(Course course) {
        courses.remove(course);
        course.setDepartment(null);
    }


}
