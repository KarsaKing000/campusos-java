package com.campusos.knowledge.dto;

import com.campusos.knowledge.entity.KnowledgeDocumentEntity;

import java.time.LocalDateTime;

public record DocumentResponse(Long id, String title, String content, String fileName,
                               String contentType, String storageKey, String status,
                               LocalDateTime createdAt) {
    public static DocumentResponse from(KnowledgeDocumentEntity document) {
        return new DocumentResponse(document.id, document.title, document.content, document.fileName,
                document.contentType, document.storageKey, document.status, document.createdAt);
    }
}
