package dev.projectmanager.auth.application;

import dev.projectmanager.auth.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import java.util.UUID;

public final class AuthDtos {
  private AuthDtos() {}

  public record RegisterRequest(@NotBlank String name, @Email String email, @NotBlank String password) {}
  public record LoginRequest(@Email String email, @NotBlank String password) {}
  public record RefreshRequest(@NotBlank String refreshToken) {}
  public record UserResponse(UUID id, String name, String email, Set<Role> roles) {}
  public record AuthResponse(String accessToken, String refreshToken, UserResponse user) {}
}

