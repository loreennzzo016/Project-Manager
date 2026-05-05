package dev.projectmanager.project.application;

import dev.projectmanager.project.domain.ProjectRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ProjectDtos {
  private ProjectDtos() {}

  public record ProjectRequest(@NotBlank String name, String description, @NotBlank String keyCode) {}
  public record MemberRequest(@NotNull UUID userId, @NotBlank String displayName, @NotBlank String email, ProjectRole role) {}
  public record MemberResponse(UUID id, UUID userId, String displayName, String email, ProjectRole role) {}
  public record ProjectResponse(UUID id, String name, String description, String keyCode, Instant createdAt, List<MemberResponse> members) {}
}

