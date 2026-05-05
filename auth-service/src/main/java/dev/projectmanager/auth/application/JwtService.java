package dev.projectmanager.auth.application;

import dev.projectmanager.auth.domain.Role;
import dev.projectmanager.auth.domain.UserAccount;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final byte[] secret;
  private final long accessTokenMinutes;

  public JwtService(
      @Value("${security.jwt.secret}") String secret,
      @Value("${security.jwt.access-token-minutes}") long accessTokenMinutes) {
    this.secret = secret.getBytes(StandardCharsets.UTF_8);
    this.accessTokenMinutes = accessTokenMinutes;
  }

  public String issueAccessToken(UserAccount user) {
    var now = Instant.now();
    var roles = user.getRoles().stream().map(Role::name).toList();
    return Jwts.builder()
        .subject(user.getId().toString())
        .claim("email", user.getEmail())
        .claim("name", user.getName())
        .claim("roles", roles)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(accessTokenMinutes * 60)))
        .signWith(Keys.hmacShaKeyFor(secret))
        .compact();
  }
}

