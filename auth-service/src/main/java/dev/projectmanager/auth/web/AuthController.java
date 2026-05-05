package dev.projectmanager.auth.web;

import dev.projectmanager.auth.application.AuthDtos.AuthResponse;
import dev.projectmanager.auth.application.AuthDtos.LoginRequest;
import dev.projectmanager.auth.application.AuthDtos.RefreshRequest;
import dev.projectmanager.auth.application.AuthDtos.RegisterRequest;
import dev.projectmanager.auth.application.AuthDtos.UserResponse;
import dev.projectmanager.auth.application.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @PostMapping("/refresh")
  AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
    return authService.refresh(request);
  }

  @GetMapping("/me")
  UserResponse me(@RequestHeader("X-User-Email") String email) {
    return authService.me(email);
  }
}
