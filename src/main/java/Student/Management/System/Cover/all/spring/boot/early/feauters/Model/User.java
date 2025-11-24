package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users",
indexes = {@Index(name = "idx_user_email", columnList = "email")})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private long id;
    @Column(nullable = false)
    @Email(message = "email must be valid")
    @NotBlank(message = "email is required")
    private String email;

    @Size(min = 8,message = "Password must be at least 8 character")
    @Column(nullable = false,name = "password")
    private String password;

    @Builder.Default
    @Column(nullable = false)
    private boolean tempPassword=false;  // true if still using temporary password

    private LocalDateTime tempPasswordExpiry;  // when the temp password expires

    @Column
    private String pendingTempPassword;

    @Column
    private LocalDateTime tempPasswordRequestedAt;

    @Column
    @Builder.Default
    private Boolean resetApproved =false;


    @Column(name = "enable", nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    //relationship
    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE })
    @JoinTable(
            name = "user_roles",
            joinColumns=@JoinColumn(name = "user_id"),
            inverseJoinColumns=@JoinColumn(name = "role_id")
    )
    private Set<Role> roles =new HashSet<>();
    /**
     * Relationships with other entities (one-to-one).
     * FetchType.LAZY prevents unnecessary data loading.
     * CascadeType.ALL allows linked entity lifecycle synchronization (optional).
     */

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Student student;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Teacher teacher;

    @OneToOne(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private HeadDpt headDpt;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Admin admin;



}
