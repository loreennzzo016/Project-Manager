package dev.projectmanager.task.infrastructure;

import dev.projectmanager.task.domain.Priority;
import dev.projectmanager.task.domain.TaskItem;
import dev.projectmanager.task.domain.TaskStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoData implements CommandLineRunner {
  public static final UUID DEMO_PROJECT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
  private final TaskRepository tasks;

  public DemoData(TaskRepository tasks) {
    this.tasks = tasks;
  }

  @Override
  public void run(String... args) {
    if (tasks.count() > 0) {
      return;
    }
    tasks.saveAll(List.of(
        task("Design auth flow", "JWT login, refresh rotation and protected gateway routes.", TaskStatus.DONE, Priority.HIGH, "backend", "security"),
        task("Build Kanban board", "Drag cards between todo, doing and done.", TaskStatus.DOING, Priority.URGENT, "frontend", "ux"),
        task("Add realtime comments", "Broadcast task comments to project subscribers.", TaskStatus.TODO, Priority.MEDIUM, "websocket")));
  }

  private TaskItem task(String title, String description, TaskStatus status, Priority priority, String... labels) {
    var task = new TaskItem();
    task.setProjectId(DEMO_PROJECT_ID);
    task.setTitle(title);
    task.setDescription(description);
    task.setStatus(status);
    task.setPriority(priority);
    task.getLabels().addAll(List.of(labels));
    return task;
  }
}
