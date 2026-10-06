package com.campusos.ai.api;

import com.campusos.ai.dto.AiTaskRequest;
import com.campusos.ai.dto.AiTaskResponse;
import com.campusos.ai.service.AiTaskService;
import com.campusos.common.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiAssistantController {
    private final AiTaskService service;
    private final AuthenticatedUserService users;

    public AiAssistantController(AiTaskService service, AuthenticatedUserService users) { this.service = service; this.users = users; }

    @PostMapping("/study-summary")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AiTaskResponse studySummary(@Valid @RequestBody InputRequest request, Authentication authentication) {
        return submit("STUDY_SUMMARY", request, authentication);
    }

    @PostMapping("/jd-analysis")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AiTaskResponse jdAnalysis(@Valid @RequestBody InputRequest request, Authentication authentication) {
        return submit("JD_ANALYSIS", request, authentication);
    }

    @PostMapping("/resume-optimization")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AiTaskResponse resumeOptimization(@Valid @RequestBody InputRequest request, Authentication authentication) {
        return submit("RESUME_OPTIMIZATION", request, authentication);
    }

    private AiTaskResponse submit(String type, InputRequest request, Authentication authentication) {
        return AiTaskResponse.from(service.submit(users.require(authentication).getId(), type, request.inputText()));
    }

    public record InputRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 200000) String inputText) {}
}
