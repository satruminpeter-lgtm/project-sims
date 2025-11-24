package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repository;
    private final UserRepository userRepository;
    private final Long RefreshTimeMs ;

    public RefreshTokenService(RefreshTokenRepository repository, UserRepository userRepository,
                               @Value("${app.jwt.refresh-expire-ms}") Long refreshTimeMs) {
        this.repository = repository;
        this.userRepository = userRepository;
        RefreshTimeMs = refreshTimeMs;
    }
    @Transactional
    public RefreshToken createForUser(User user,String tokenStr){
        RefreshToken t = RefreshToken.builder()
                .token(tokenStr)
                .user(user)
                .expiry(Instant.now().plusMillis(RefreshTimeMs))
                .revoked(false)
                .build();
        return repository.save(t);
    }
    //check valid token from DB
    public Optional<RefreshToken> findByToken(String token){
        return repository.findByToken(token).filter(rt->!rt.isRevoked() &&
                rt.getExpiry().isAfter(Instant.now()));
    }
    //Marks a token as revoked, meaning it can no longer be used.
    @Transactional
    public void revoke(RefreshToken rt){
        rt.setRevoked(true);
        repository.save(rt);
    }
    /*
    * Finds all non-revoked refresh tokens belonging to a specific user.
    * Marks them all as revoked.
    * Ensures no previous session of that user can still refresh tokens.
    * */
    @Transactional
    public void revokeAllForUser(User user){
        repository.findAllByUserAndRevokedFalse(user).forEach(r ->{
            r.setRevoked(true);
            repository.save(r);
        } );
    }
    /*
    * Permanently removes all refresh tokens for that user from the database.
    * Used for clean-up, e.g., when deleting a user account.
    * */
    @Transactional
    public void  deleteAllForUser(User user){
        repository.deleteAllByUser(user);
    }
}
