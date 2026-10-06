package com.campusos.career.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record InterviewRequest(Long jobId, LocalDateTime interviewAt, @Size(max = 100000) String notes,
                               @Size(max = 40) String result) {
}
