package dev.projectmanager.project.web;

import dev.projectmanager.project.application.ProjectApplicationService;
import dev.projectmanager.project.application.ProjectDtos.MemberRequest;
import dev.projectmanager.project.application.ProjectDtos.ProjectRequest;
import dev.projectmanager.project.application.ProjectDtos.ProjectResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects")
public class ProjectController {
  private final ProjectApplicationService service;

  public ProjectController(ProjectApplicationService service) {
    this.service = service;
  }

  @GetMapping
  List<ProjectResponse> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  ProjectResponse get(@PathVariable UUID id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
    return service.create(request);
  }

  @PostMapping("/{id}/members")
  ProjectResponse addMember(@PathVariable UUID id, @Valid @RequestBody MemberRequest request) {
    return service.addMember(id, request);
  }
}

