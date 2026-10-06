package com.campusos.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("ai_tasks")
public class AiTaskEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public String taskType;
    public String inputText;
    public String resultText;
    public String status;
    public String errorMessage;
    public LocalDateTime createdAt;
    public LocalDateTime startedAt;
    public LocalDateTime finishedAt;
    public LocalDateTime updatedAt;
    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
