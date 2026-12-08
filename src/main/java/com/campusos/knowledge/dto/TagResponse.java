package com.campusos.knowledge.dto;

import com.campusos.knowledge.entity.KnowledgeTagEntity;

public record TagResponse(Long id, String name) {
    public static TagResponse from(KnowledgeTagEntity tag) {
        return new TagResponse(tag.id, tag.name);
    }
}
