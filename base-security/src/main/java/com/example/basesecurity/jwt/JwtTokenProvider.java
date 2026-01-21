package com.example.basesecurity.jwt;

import com.example.basesecurity.config.JwtProperties;
import com.example.basesecurity.context.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private final JwtProperties properties;
    private final Key key;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(ensureSecretLength(properties.getSecret())));
    }

    private String ensureSecretLength(String secret) {
        if (secret.length() >= 64) {
            return secret;
        }
        return String.format("%1$-" + 64 + "s", secret).replace(' ', '0');
    }

    public String generateAccessToken(UserPrincipal principal) {
        Map<String, Object> claims = buildCommonClaims(principal);
        return buildToken(claims, properties.getAccessTokenTtl(), principal.getUsername());
    }

    public String generateRefreshToken(UserPrincipal principal) {
        Map<String, Object> claims = buildCommonClaims(principal);
        claims.put("type", "refresh");
        return buildToken(claims, properties.getRefreshTokenTtl(), principal.getUsername());
    }

    private Map<String, Object> buildCommonClaims(UserPrincipal principal) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", principal.getUserId());
        claims.put("role", principal.getRole().name());
        claims.put("org", principal.getOrgId());
        claims.put("perms", principal.getPermissions());
        return claims;
    }

    private String buildToken(Map<String, Object> claims, java.time.Duration ttl, String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(now.plus(ttl)))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseClaims(token);
        UserPrincipal principal = new UserPrincipal(
            claims.get("uid", Long.class),
            claims.getSubject(),
            "",
            com.example.basemodel.domain.enums.RoleType.valueOf(claims.get("role", String.class)),
            claims.get("org", Long.class),
            new java.util.HashSet<>(claims.get("perms", java.util.List.class))
        );
        return new UsernamePasswordAuthenticationToken(principal, token, principal.getAuthorities());
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    public Instant getExpiration(String token) {
        return parseClaims(token).getExpiration().toInstant();
    }
}
