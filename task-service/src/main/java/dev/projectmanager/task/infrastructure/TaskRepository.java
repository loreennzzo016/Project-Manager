package dev.projectmanager.task.infrastructure;

import dev.projectmanager.task.domain.TaskItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskItem, UUID> {
  List<TaskItem> findByProjectIdOrderByUpdatedAtDesc(UUID projectId);
}

