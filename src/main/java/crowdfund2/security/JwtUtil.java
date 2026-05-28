package crowdfund2.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // ✅ 32+ chars (VERY IMPORTANT)
    private final String SECRET = "my_super_secret_key_1234567890123456";

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // 🔥 GENERATE TOKEN
    public String generateToken(Long userId, String email) {
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 🔥 EXTRACT CLAIMS
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 🔥 GET USER ID
    public Long extractUserId(String token) {
        return extractClaims(token).get("userId", Long.class);
    }

    // 🔥 GET EMAIL
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }
}