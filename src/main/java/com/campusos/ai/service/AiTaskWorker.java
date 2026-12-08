package com.campusos.ai.service;

import com.campusos.ai.entity.AiTaskEntity;
import com.campusos.ai.integration.AgentResearcherClient;
import com.campusos.ai.mapper.AiTaskMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AiTaskWorker {
    private final AiTaskMapper mapper;
    private final AgentResearcherClient agentClient;

    public AiTaskWorker(AiTaskMapper mapper, AgentResearcherClient agentClient) {
        this.mapper = mapper; this.agentClient = agentClient;
    }

    @Async("aiTaskExecutor")
    public void processAsync(Long taskId) { process(taskId); }

    public void process(Long taskId) {
        AiTaskEntity task = mapper.selectById(taskId);
        if (task == null || "SUCCEEDED".equals(task.status)) return;
        task.status = "RUNNING"; task.startedAt = LocalDateTime.now(); task.updatedAt = task.startedAt; mapper.updateById(task);
        try {
            task.resultText = agentClient.execute(task.taskType, task.inputText);
            task.status = "SUCCEEDED";
            task.errorMessage = null;
        } catch (Exception exception) {
            task.status = "FAILED";
            task.errorMessage = trim(exception.getMessage());
        }
        task.finishedAt = LocalDateTime.now(); task.updatedAt = task.finishedAt; mapper.updateById(task);
    }

    private String trim(String message) {
        if (message == null) return "AI task failed";
        return message.length() > 1000 ? message.substring(0, 1000) : message;
    }
}
