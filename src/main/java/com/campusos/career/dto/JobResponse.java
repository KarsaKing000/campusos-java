package com.campusos.career.dto;

import com.campusos.career.entity.CareerJobEntity;

import java.time.LocalDateTime;

public record JobResponse(Long id, String company, String title, String jdContent, String skills,
                          String status, LocalDateTime createdAt) {
    public static JobResponse from(CareerJobEntity job) {
        return new JobResponse(job.id, job.company, job.title, job.jdContent, job.skills, job.status, job.createdAt);
    }
}
