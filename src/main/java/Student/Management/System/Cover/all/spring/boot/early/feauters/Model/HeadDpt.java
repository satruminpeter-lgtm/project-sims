package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "head_Of_Dpt",
        indexes = {
                @Index(name = "idx_head_name", columnList = "first_name, last_name"),
                @Index(name = "idx_department_id", columnList = "department_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "department_id") // only one head per department
        }
)
public class HeadDpt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false,name = "first_name")
    private String firstName;
    @Column(nullable = false,name = "last_name")
    private String lastName;
    @Column(nullable = false,name = "gender")
    @Enumerated(EnumType.STRING)
    private Gender gender;
    public String getFullName(){
        return firstName+" "+lastName;
    }
    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;



    @OneToOne(fetch = FetchType.EAGER,cascade = CascadeType.ALL)
    @JoinColumn(name="user_id",referencedColumnName = "id")
    private User user;

    //one head to one department
    @OneToOne(fetch = FetchType.EAGER,cascade = {CascadeType.PERSIST,CascadeType.MERGE},orphanRemoval = true)
    @JoinColumn(name = "department_id",unique = true,referencedColumnName = "id")
    private Department department;


    public void assignDepartment(Department department) {
        this.department = department;
        department.setHeadDpt(this);
    }

    public void removeDepartment() {
        if (this.department != null) {
            this.department.setHeadDpt(null);
            this.department = null;
        }
    }


}
