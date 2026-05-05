package dev.projectmanager.auth.application;

import dev.projectmanager.auth.application.AuthDtos.AuthResponse;
import dev.projectmanager.auth.application.AuthDtos.LoginRequest;
import dev.projectmanager.auth.application.AuthDtos.RefreshRequest;
import dev.projectmanager.auth.application.AuthDtos.RegisterRequest;
import dev.projectmanager.auth.application.AuthDtos.UserResponse;
import dev.projectmanager.auth.domain.RefreshToken;
import dev.projectmanager.auth.domain.Role;
import dev.projectmanager.auth.domain.UserAccount;
import dev.projectmanager.auth.infrastructure.RefreshTokenRepository;
import dev.projectmanager.auth.infrastructure.UserAccountRepository;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserAccountRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final long refreshTokenDays;

  public AuthService(
      UserAccountRepository users,
      RefreshTokenRepository refreshTokens,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      @Value("${security.jwt.refresh-token-days}") long refreshTokenDays) {
    this.users = users;
    this.refreshTokens = refreshTokens;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.refreshTokenDays = refreshTokenDays;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if (users.existsByEmailIgnoreCase(request.email())) {
      throw new IllegalArgumentException("Email is already registered");
    }
    var user = new UserAccount();
    user.setName(request.name());
    user.setEmail(request.email().toLowerCase());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.getRoles().add(Role.USER);
    users.save(user);
    return responseFor(user);
  }

  @Transactional
  public AuthResponse login(LoginRequest request) {
    var user = users.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new IllegalArgumentException("Invalid credentials");
    }
    return responseFor(user);
  }

  @Transactional
  public AuthResponse refresh(RefreshRequest request) {
    var existing = refreshTokens.findByToken(request.refreshToken())
        .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
    if (existing.getRevokedAt() != null || existing.getExpiresAt().isBefore(Instant.now())) {
      throw new IllegalArgumentException("Expired refresh token");
    }
    existing.setRevokedAt(Instant.now());
    return responseFor(existing.getUser());
  }

  public UserResponse me(String email) {
    return users.findByEmailIgnoreCase(email).map(this::userResponse)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
  }

  public void createDemoAdmin() {
    if (users.existsByEmailIgnoreCase("admin@projectmanager.dev")) {
      return;
    }
    var user = new UserAccount();
    user.setName("Admin User");
    user.setEmail("admin@projectmanager.dev");
    user.setPasswordHash(passwordEncoder.encode("admin123"));
    user.getRoles().addAll(Set.of(Role.ADMIN, Role.USER));
    users.save(user);
  }

  private AuthResponse responseFor(UserAccount user) {
    var refresh = new RefreshToken();
    refresh.setToken(UUID.randomUUID().toString());
    refresh.setUser(user);
    refresh.setExpiresAt(Instant.now().plusSeconds(refreshTokenDays * 24 * 60 * 60));
    refreshTokens.save(refresh);
    return new AuthResponse(jwtService.issueAccessToken(user), refresh.getToken(), userResponse(user));
  }

  private UserResponse userResponse(UserAccount user) {
    return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRoles());
  }
}

