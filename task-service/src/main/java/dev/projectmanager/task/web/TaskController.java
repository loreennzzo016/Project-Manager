package dev.projectmanager.task.web;

import dev.projectmanager.task.application.TaskApplicationService;
import dev.projectmanager.task.application.TaskDtos.CommentRequest;
import dev.projectmanager.task.application.TaskDtos.MoveTaskRequest;
import dev.projectmanager.task.application.TaskDtos.TaskRequest;
import dev.projectmanager.task.application.TaskDtos.TaskResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskController {
  private final TaskApplicationService service;

  public TaskController(TaskApplicationService service) {
    this.service = service;
  }

  @GetMapping
  List<TaskResponse> list(@RequestParam UUID projectId) {
    return service.list(projectId);
  }

  @GetMapping("/{id}")
  TaskResponse get(@PathVariable UUID id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  TaskResponse create(@Valid @RequestBody TaskRequest request) {
    return service.create(request);
  }

  @PatchMapping("/{id}/status")
  TaskResponse move(@PathVariable UUID id, @Valid @RequestBody MoveTaskRequest request) {
    return service.move(id, request);
  }

  @PostMapping("/{id}/comments")
  TaskResponse comment(@PathVariable UUID id, @Valid @RequestBody CommentRequest request) {
    return service.comment(id, request);
  }
}

