package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "results",
        indexes = {
                @Index(name = "idx_result_student", columnList = "student_id"),
                @Index(name = "idx_result_subject", columnList = "subject_id"),
                @Index(name = "idx_result_teacher", columnList = "teacher_id")
        }

)
public class Result {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Marks obtained in the subject (can be partial or final). */
    @Column(nullable = false)
    private Double marks;
    /** Timestamp when the result was recorded or last updated. */
    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime recordAt=LocalDateTime.now();

    // ---------------- RELATIONSHIPS ----------------

    /**
     * Many results belong to one student.
     * Lazy fetching avoids loading all results when retrieving a student.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;


    /**
     * Many results belong to one subject.
     * Useful for aggregating average or top marks per subject.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;


    /**
     * Many results are given by one teacher.
     * Cascade not included to prevent deleting teacher when result is removed.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;


}
