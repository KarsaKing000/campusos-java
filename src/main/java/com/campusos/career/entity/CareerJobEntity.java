package com.campusos.career.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("career_jobs")
public class CareerJobEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public String company;
    public String title;
    public String jdContent;
    public String skills;
    public String status;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
