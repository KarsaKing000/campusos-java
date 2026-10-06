package com.campusos.ai.api;

import com.campusos.ai.dto.AiTaskRequest;
import com.campusos.ai.dto.AiTaskResponse;
import com.campusos.ai.service.AiTaskService;
import com.campusos.common.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/tasks")
public class AiTaskController {
    private final AiTaskService service;
    private final AuthenticatedUserService users;

    public AiTaskController(AiTaskService service, AuthenticatedUserService users) { this.service = service; this.users = users; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AiTaskResponse submit(@Valid @RequestBody AiTaskRequest request, Authentication authentication) {
        return AiTaskResponse.from(service.submit(users.require(authentication).getId(), request.taskType(), request.inputText()));
    }

    @GetMapping("/{id}")
    public AiTaskResponse get(@PathVariable Long id, Authentication authentication) {
        var task = service.getOwned(users.require(authentication).getId(), id);
        if (task == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "AI task not found");
        return AiTaskResponse.from(task);
    }

    @GetMapping
    public List<AiTaskResponse> list(Authentication authentication) {
        return service.listOwned(users.require(authentication).getId()).stream().map(AiTaskResponse::from).toList();
    }
}
