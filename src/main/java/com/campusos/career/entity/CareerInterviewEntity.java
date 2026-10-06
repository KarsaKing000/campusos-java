package com.campusos.career.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("career_interviews")
public class CareerInterviewEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public Long jobId;
    public LocalDateTime interviewAt;
    public String notes;
    public String result;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
