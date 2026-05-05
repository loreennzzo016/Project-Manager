package dev.projectmanager.project.infrastructure;

import dev.projectmanager.project.domain.Project;
import dev.projectmanager.project.domain.ProjectMember;
import dev.projectmanager.project.domain.ProjectRole;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoData implements CommandLineRunner {
  private final ProjectRepository projects;

  public DemoData(ProjectRepository projects) {
    this.projects = projects;
  }

  @Override
  public void run(String... args) {
    if (projects.count() > 0) {
      return;
    }
    var project = new Project();
    project.setName("Project Manager Pro");
    project.setDescription("Launch the microservices Kanban workspace.");
    project.setKeyCode("PMP");
    var owner = new ProjectMember();
    owner.setProject(project);
    owner.setUserId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    owner.setDisplayName("Admin User");
    owner.setEmail("admin@projectmanager.dev");
    owner.setRole(ProjectRole.OWNER);
    project.getMembers().add(owner);
    projects.save(project);
  }
}
