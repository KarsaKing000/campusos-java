package com.campusos.project.dto;

import com.campusos.project.entity.CampusProjectEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProjectResponse(Long id, String name, String description, String status,
                              LocalDate startedAt, LocalDate endedAt, LocalDateTime createdAt) {
    public static ProjectResponse from(CampusProjectEntity project) {
        return new ProjectResponse(project.id, project.name, project.description, project.status,
                project.startedAt, project.endedAt, project.createdAt);
    }
}
