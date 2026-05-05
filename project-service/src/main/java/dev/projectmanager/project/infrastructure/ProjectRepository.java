package dev.projectmanager.project.infrastructure;

import dev.projectmanager.project.domain.Project;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
  boolean existsByKeyCode(String keyCode);
}

