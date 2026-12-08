package com.campusos.ai.dto;

import com.campusos.ai.entity.AiTaskEntity;

import java.time.LocalDateTime;

public record AiTaskResponse(Long id, String taskType, String status, String inputText,
                             String resultText, String errorMessage, LocalDateTime createdAt,
                             LocalDateTime startedAt, LocalDateTime finishedAt) {
    public static AiTaskResponse from(AiTaskEntity task) {
        return new AiTaskResponse(task.id, task.taskType, task.status, task.inputText, task.resultText,
                task.errorMessage, task.createdAt, task.startedAt, task.finishedAt);
    }
}
