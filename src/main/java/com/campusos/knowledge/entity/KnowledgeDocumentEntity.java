package com.campusos.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("knowledge_documents")
public class KnowledgeDocumentEntity {
    @TableId(type = IdType.ASSIGN_ID)
    public Long id;
    public Long ownerId;
    public String title;
    public String content;
    public String fileName;
    public String contentType;
    public String storageKey;
    public String status;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
