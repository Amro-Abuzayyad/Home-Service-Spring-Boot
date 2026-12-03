package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.UserRole;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.security.core.GrantedAuthority;

import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class JwtUtilService {

    @Value("${jwt.secret}") //1000 + 60*60 * 24
    private String secret;
    private SecretKey key;

    private final long expiration = 86400000L; // 1 day in milliseconds

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(UserDetails userDetails) {
        List<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("authorities", authorities)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", userDetails.getAuthorities().iterator().next().getAuthority())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 30))
                .signWith(key)
                .compact();
    }
    public String generateShortToken(String userName, UserRole role) {
        return Jwts.builder()
                .subject(userName)
                .claim("authorities", List.of("ROLE_" + role.name())) // ✅ key change
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 15))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }
    public UserRole extractUserRole(String token) {
        Claims claims = getClaims(token);
        String role = (String) claims.get("role");
        return UserRole.valueOf(role);
    }
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token); // Just to ensure token is valid and parsable
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    public Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    public List<String> extractAuthorities(String token) {
        Claims claims = extractAllClaims(token);
        Object rawAuthorities = claims.get("authorities");
        if (rawAuthorities instanceof List<?>) {
            return (List<String>) rawAuthorities;
        }
        return new ArrayList<>();
    }


    public boolean validateRefreshToken(String refreshToken, UserDetails userDetails) {
        try {
            String username = extractUsername(refreshToken);
            return username.equals(userDetails.getUsername()) && !isRefreshTokenExpired(refreshToken);
        }
        catch (ExpiredJwtException e) {
            // Token is expired
            return false;
        } catch (UnsupportedJwtException | MalformedJwtException |
                 SignatureException | IllegalArgumentException e) {
            // Token is invalid in various ways
            return false;
        }

    }
    private boolean isRefreshTokenExpired(String refreshToken) {
        return getClaims(refreshToken).getExpiration().before(new Date());
    }
    private boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }
    public boolean isShortTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
