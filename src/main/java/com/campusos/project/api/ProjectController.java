package com.campusos.project.api;

import com.campusos.common.service.AuthenticatedUserService;
import com.campusos.project.dto.ProjectRequest;
import com.campusos.project.dto.ProjectResponse;
import com.campusos.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService service;
    private final AuthenticatedUserService users;

    public ProjectController(ProjectService service, AuthenticatedUserService users) {
        this.service = service;
        this.users = users;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request, Authentication authentication) {
        Long ownerId = users.require(authentication).getId();
        return ProjectResponse.from(service.create(ownerId, request.name(), request.description(), request.status(),
                request.startedAt(), request.endedAt()));
    }

    @GetMapping
    public List<ProjectResponse> list(Authentication authentication) {
        return service.list(users.require(authentication).getId()).stream().map(ProjectResponse::from).toList();
    }
}
