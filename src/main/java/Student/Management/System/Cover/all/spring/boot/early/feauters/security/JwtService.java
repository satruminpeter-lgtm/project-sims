package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService {
    private final Key signingKey;
    private final Long accessTokens;
    private final Long refreshTokenMs;

    public JwtService(@Value("${app.jwt.token}") String Base64Secret,
                      @Value("${app.jwt.access-expire-ms}") Long accessTokens,
                      @Value("${app.jwt.refresh-expire-ms}") Long refreshTokenMs) {
        this.signingKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(Base64Secret));
        this.accessTokens = accessTokens;
        this.refreshTokenMs = refreshTokenMs;
    }


    /* Generate token  */
   public String generateAccessToken(String subject,Collection<String> roles){
       Map<String,Object> claims=new HashMap<>();
       claims.put("roles",roles);
       Instant now=Instant.now();
       return Jwts.builder()
               .setClaims(claims)
               .setSubject(subject)
               .setIssuedAt(Date.from(now))
               .setExpiration(Date.from(now.plusMillis(accessTokens)))
               .signWith(signingKey,SignatureAlgorithm.HS256)
               .compact();
   }
    /*
    generate refresh token
     */
    public String generateRefreshToken(String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(refreshTokenMs))) // longer than access token
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

//    public String generateRefreshToken(String token){
//       return UUID.randomUUID().toString()+" "+UUID.randomUUID().toString();
//   }
    /*
    Parse the token
     */
    public Claims parseClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    /*
    Extract token
     */
  public String extractSubject(String token){
      return extractClaims(token,Claims::getSubject);
  }
  /*check roles*/
    @SuppressWarnings("uncheked")
    public List<String> extractRoles(String token){
        return Optional.ofNullable(parseClaims(token).get("roles",List.class))
                .map(list -> (List<String>)list)
                .orElse(Collections.emptyList());

    }

   public  <T> T extractClaims(String token,Function<Claims,T> claimsResolver){
      Claims claims=parseClaims(token);
      return claimsResolver.apply(claims);
   }
   /* check if token is expired*/
   public boolean isTokenExpired(String token){
       Date exp=extractClaims(token,Claims::getExpiration);
       return exp.before(new Date());
   }
   public Date extractExpiration(String token){
       return extractClaims(token,Claims::getExpiration);
   }
}
