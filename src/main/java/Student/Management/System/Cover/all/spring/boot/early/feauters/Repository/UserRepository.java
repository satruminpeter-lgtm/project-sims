package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    //Find user by email, eagerly fetching roles to avoid lazy loading issues
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByEmail(String username);

    //check if a user exist bt email
    boolean existsByEmail(@NotBlank @Email String email);

    //Fetch user with student/teacher or head details
    @EntityGraph(attributePaths = {"student","teacher","headDpt","roles"})
    Optional<User> findWthDetailsByEmail(String email);

    //find all users enabled
    List<User> findByEnabledTrue();

}
