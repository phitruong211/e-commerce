package ecommerce.ecommerce_ass1.common.security;

import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        byte[] secretBytes = Decoders.BASE64URL.decode(props.secret());
        this.key = Keys.hmacShaKeyFor(secretBytes);
    }

    public String generateAccessToken(UserEntity user) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.accessTokenExpMinutes(), ChronoUnit.MINUTES);

        String role = user.getRole() != null ? user.getRole().getRoleName() : "GUEST";

        return Jwts.builder()
                .subject(user.getPhone())
                .claims(Map.of(
                        "uid", user.getId().toString(),
                        "role", role,
                        "typ", "access"
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(UserEntity user, String jti) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.refreshTokenExpDays(), ChronoUnit.DAYS);

        return Jwts.builder()
                .id(jti)
                .subject(user.getPhone())
                .claims(Map.of(
                        "uid", user.getId().toString(),
                        "typ", "refresh"
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }
}
