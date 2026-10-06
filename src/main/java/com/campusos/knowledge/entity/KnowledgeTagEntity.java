package com.campusos.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("knowledge_tags")
public class KnowledgeTagEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public String name;
    public LocalDateTime createdAt;

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getName() { return name; }
}
