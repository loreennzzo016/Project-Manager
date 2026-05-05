package dev.projectmanager.task.application;

import dev.projectmanager.task.application.TaskDtos.CommentRequest;
import dev.projectmanager.task.application.TaskDtos.CommentResponse;
import dev.projectmanager.task.application.TaskDtos.MoveTaskRequest;
import dev.projectmanager.task.application.TaskDtos.TaskEvent;
import dev.projectmanager.task.application.TaskDtos.TaskRequest;
import dev.projectmanager.task.application.TaskDtos.TaskResponse;
import dev.projectmanager.task.domain.Priority;
import dev.projectmanager.task.domain.TaskComment;
import dev.projectmanager.task.domain.TaskItem;
import dev.projectmanager.task.infrastructure.TaskRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskApplicationService {
  private final TaskRepository tasks;
  private final SimpMessagingTemplate messaging;

  public TaskApplicationService(TaskRepository tasks, SimpMessagingTemplate messaging) {
    this.tasks = tasks;
    this.messaging = messaging;
  }

  @Transactional(readOnly = true)
  public List<TaskResponse> list(UUID projectId) {
    return tasks.findByProjectIdOrderByUpdatedAtDesc(projectId).stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public TaskResponse get(UUID id) {
    return tasks.findById(id).map(this::toResponse).orElseThrow();
  }

  @Transactional
  public TaskResponse create(TaskRequest request) {
    var task = new TaskItem();
    task.setProjectId(request.projectId());
    task.setTitle(request.title());
    task.setDescription(request.description());
    task.setPriority(request.priority() == null ? Priority.MEDIUM : request.priority());
    task.setAssigneeId(request.assigneeId());
    if (request.labels() != null) {
      task.getLabels().addAll(request.labels());
    }
    var response = toResponse(tasks.save(task));
    publish("created", response);
    return response;
  }

  @Transactional
  public TaskResponse move(UUID id, MoveTaskRequest request) {
    var task = tasks.findById(id).orElseThrow();
    task.setStatus(request.status());
    var response = toResponse(task);
    publish("moved", response);
    return response;
  }

  @Transactional
  public TaskResponse comment(UUID id, CommentRequest request) {
    var task = tasks.findById(id).orElseThrow();
    var comment = new TaskComment();
    comment.setTask(task);
    comment.setAuthorId(request.authorId());
    comment.setAuthorName(request.authorName());
    comment.setBody(request.body());
    task.getComments().add(comment);
    var response = toResponse(task);
    publish("commented", response);
    return response;
  }

  private void publish(String type, TaskResponse task) {
    messaging.convertAndSend("/topic/projects/" + task.projectId(), new TaskEvent(type, task.projectId(), task));
  }

  private TaskResponse toResponse(TaskItem task) {
    var comments = task.getComments().stream()
        .map(comment -> new CommentResponse(comment.getId(), comment.getAuthorId(), comment.getAuthorName(), comment.getBody(), comment.getCreatedAt()))
        .toList();
    return new TaskResponse(
        task.getId(),
        task.getProjectId(),
        task.getTitle(),
        task.getDescription(),
        task.getStatus(),
        task.getPriority(),
        task.getLabels(),
        task.getAssigneeId(),
        task.getCreatedAt(),
        task.getUpdatedAt(),
        comments);
  }
}
