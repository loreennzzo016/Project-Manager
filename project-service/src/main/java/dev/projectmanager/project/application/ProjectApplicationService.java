package dev.projectmanager.project.application;

import dev.projectmanager.project.application.ProjectDtos.MemberRequest;
import dev.projectmanager.project.application.ProjectDtos.MemberResponse;
import dev.projectmanager.project.application.ProjectDtos.ProjectRequest;
import dev.projectmanager.project.application.ProjectDtos.ProjectResponse;
import dev.projectmanager.project.domain.Project;
import dev.projectmanager.project.domain.ProjectMember;
import dev.projectmanager.project.domain.ProjectRole;
import dev.projectmanager.project.infrastructure.ProjectRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectApplicationService {
  private final ProjectRepository projects;

  public ProjectApplicationService(ProjectRepository projects) {
    this.projects = projects;
  }

  @Transactional(readOnly = true)
  public List<ProjectResponse> list() {
    return projects.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public ProjectResponse get(UUID id) {
    return projects.findById(id).map(this::toResponse).orElseThrow();
  }

  @Transactional
  public ProjectResponse create(ProjectRequest request) {
    if (projects.existsByKeyCode(request.keyCode())) {
      throw new IllegalArgumentException("Project key already exists");
    }
    var project = new Project();
    project.setName(request.name());
    project.setDescription(request.description());
    project.setKeyCode(request.keyCode().toUpperCase());
    return toResponse(projects.save(project));
  }

  @Transactional
  public ProjectResponse addMember(UUID projectId, MemberRequest request) {
    var project = projects.findById(projectId).orElseThrow();
    var member = new ProjectMember();
    member.setProject(project);
    member.setUserId(request.userId());
    member.setDisplayName(request.displayName());
    member.setEmail(request.email());
    member.setRole(request.role() == null ? ProjectRole.MEMBER : request.role());
    project.getMembers().add(member);
    return toResponse(project);
  }

  private ProjectResponse toResponse(Project project) {
    var members = project.getMembers().stream()
        .map(member -> new MemberResponse(member.getId(), member.getUserId(), member.getDisplayName(), member.getEmail(), member.getRole()))
        .toList();
    return new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getKeyCode(), project.getCreatedAt(), members);
  }
}
