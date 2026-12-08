package com.campusos.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("campus_projects")
public class CampusProjectEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public String name;
    public String description;
    public String status;
    public LocalDate startedAt;
    public LocalDate endedAt;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
