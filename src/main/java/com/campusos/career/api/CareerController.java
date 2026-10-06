package com.campusos.career.api;

import com.campusos.career.dto.*;
import com.campusos.career.entity.ResumeVersionEntity;
import com.campusos.career.service.CareerService;
import com.campusos.common.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/career")
public class CareerController {
    private final CareerService service;
    private final AuthenticatedUserService users;

    public CareerController(CareerService service, AuthenticatedUserService users) { this.service = service; this.users = users; }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse createJob(@Valid @RequestBody JobRequest request, Authentication authentication) {
        Long ownerId = users.require(authentication).getId();
        return JobResponse.from(service.createJob(ownerId, request.company(), request.title(), request.jdContent(), request.skills(), request.status()));
    }

    @GetMapping("/jobs")
    public java.util.List<JobResponse> jobs(Authentication authentication) {
        return service.listJobs(users.require(authentication).getId()).stream().map(JobResponse::from).toList();
    }

    @PostMapping("/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> interview(@Valid @RequestBody InterviewRequest request, Authentication authentication) {
        var saved = service.addInterview(users.require(authentication).getId(), request.jobId(), request.interviewAt(), request.notes(), request.result());
        return Map.of("id", saved.id, "status", "SAVED");
    }

    @PostMapping("/resumes")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> resume(@Valid @RequestBody ResumeRequest request, Authentication authentication) {
        ResumeVersionEntity saved = service.addResume(users.require(authentication).getId(), request.title(), request.content());
        return Map.of("id", saved.id, "versionNo", saved.versionNo, "title", saved.title);
    }
}
