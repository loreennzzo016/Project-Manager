package dev.projectmanager.task.application;

import dev.projectmanager.task.domain.Priority;
import dev.projectmanager.task.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class TaskDtos {
  private TaskDtos() {}

  public record TaskRequest(@NotNull UUID projectId, @NotBlank String title, String description, Priority priority, Set<String> labels, UUID assigneeId) {}
  public record MoveTaskRequest(@NotNull TaskStatus status) {}
  public record CommentRequest(@NotNull UUID authorId, @NotBlank String authorName, @NotBlank String body) {}
  public record CommentResponse(UUID id, UUID authorId, String authorName, String body, Instant createdAt) {}
  public record TaskResponse(UUID id, UUID projectId, String title, String description, TaskStatus status, Priority priority, Set<String> labels, UUID assigneeId, Instant createdAt, Instant updatedAt, List<CommentResponse> comments) {}
  public record TaskEvent(String type, UUID projectId, TaskResponse task) {}
}

