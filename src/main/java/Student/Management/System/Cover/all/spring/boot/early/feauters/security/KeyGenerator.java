package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;

public class KeyGenerator {
    public static void main(String[] args) {
        SecretKey key= Keys.secretKeyFor(SignatureAlgorithm.HS256);
        String base64Key= Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.printf("your jwt secret key(base64)= "+base64Key);
    }
}