package dev.projectmanager.auth.infrastructure;

import dev.projectmanager.auth.application.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoData implements CommandLineRunner {
  private final AuthService authService;

  public DemoData(AuthService authService) {
    this.authService = authService;
  }

  @Override
  public void run(String... args) {
    authService.createDemoAdmin();
  }
}
