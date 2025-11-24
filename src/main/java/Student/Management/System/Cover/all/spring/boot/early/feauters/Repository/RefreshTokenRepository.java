package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.RefreshToken;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByToken(String token);
    List<RefreshToken> findAllByUserAndRevokedFalse(User user);
    void deleteAllByUser(User user);
}
