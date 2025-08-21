package com.skd.qwikbit.security.jwt;

import com.skd.qwikbit.Service.UserDetailImpl;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * Helper class: create, read, and validate JWTs.
 * Think of it as a tiny “token factory & inspector”.
 */

@Component
public class JwtUtils {

    // -------- Values loaded from application.properties ----------
    @Value("${jwt.secret}")
    private String jwtSecret;          // base64-encoded key

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;       // unused in current code, but good to have

    /* -------------------------------------------------
       1. EXTRACT TOKEN FROM HTTP HEADER
       ------------------------------------------------- */
    // Incoming header looks like:  Authorization: Bearer <JWT>
    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // remove "Bearer "
        }
        return null;
    }

    /* -------------------------------------------------
       2. BUILD A NEW TOKEN AFTER LOGIN
       ------------------------------------------------- */
    // Takes the authenticated user and packs username & roles into the token.
    public String generateToken(UserDetailImpl userDetails) {
        String username = userDetails.getUsername();

        // Combine authorities (e.g., ROLE_USER,ROLE_ADMIN) into one string
        String roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .subject(username)                        // who
                .claim("roles", roles)                    // what they can do
                .issuedAt(new Date())                     // when issued
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs)) // 2 days
                .signWith(key())                          // sign with secret
                .compact();                               // build the string
    }

    /* -------------------------------------------------
       3. GET USERNAME FROM AN EXISTING TOKEN
       ------------------------------------------------- */
    // Safe to call AFTER validateToken has passed.
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) key())            // verify signature
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();                            // return username
    }

    /* -------------------------------------------------
       4. CHECK TOKEN SIGNATURE & EXPIRY
       ------------------------------------------------- */
    public Boolean validateToken(String authToken) {
        try {
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseSignedClaims(authToken);
            return true; // token is valid & not expired
        } catch (JwtException | IllegalArgumentException e) {
            // Could log here; for now wrap in RuntimeException
            throw new RuntimeException("Invalid JWT: " + e.getMessage(), e);
        }
    }

    /* -------------------------------------------------
       5. CREATE CRYPTO KEY FROM CONFIGURED SECRET
       ------------------------------------------------- */
    // Spring will decode base64 string and produce an HMAC-SHA256 key.
    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }
}