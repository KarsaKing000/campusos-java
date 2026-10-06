package com.campusos.knowledge.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.knowledge.entity.KnowledgeDocumentEntity;
import com.campusos.knowledge.entity.KnowledgeTagEntity;
import com.campusos.knowledge.mapper.KnowledgeDocumentMapper;
import com.campusos.knowledge.mapper.KnowledgeTagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class KnowledgeService {
    private final KnowledgeDocumentMapper documentMapper;
    private final KnowledgeTagMapper tagMapper;

    public KnowledgeService(KnowledgeDocumentMapper documentMapper, KnowledgeTagMapper tagMapper) {
        this.documentMapper = documentMapper;
        this.tagMapper = tagMapper;
    }

    @Transactional
    public KnowledgeDocumentEntity createDocument(Long ownerId, String title, String content,
                                                   String fileName, String contentType, String storageKey) {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeDocumentEntity document = new KnowledgeDocumentEntity();
        document.ownerId = ownerId;
        document.title = title.trim();
        document.content = content == null ? "" : content;
        document.fileName = fileName;
        document.contentType = contentType;
        document.storageKey = storageKey;
        document.status = "READY";
        document.createdAt = now;
        document.updatedAt = now;
        documentMapper.insert(document);
        return document;
    }

    public List<KnowledgeDocumentEntity> listDocuments(Long ownerId) {
        return documentMapper.selectList(Wrappers.<KnowledgeDocumentEntity>lambdaQuery()
                .eq(KnowledgeDocumentEntity::getOwnerId, ownerId)
                .orderByDesc(KnowledgeDocumentEntity::getCreatedAt));
    }

    public KnowledgeDocumentEntity getDocument(Long ownerId, Long id) {
        return documentMapper.selectOne(Wrappers.<KnowledgeDocumentEntity>lambdaQuery()
                .eq(KnowledgeDocumentEntity::getId, id)
                .eq(KnowledgeDocumentEntity::getOwnerId, ownerId));
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        KnowledgeDocumentEntity document = documentMapper.selectById(id);
        if (document != null) {
            document.status = status;
            document.updatedAt = LocalDateTime.now();
            documentMapper.updateById(document);
        }
    }

    @Transactional
    public KnowledgeTagEntity createTag(Long ownerId, String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        KnowledgeTagEntity existing = tagMapper.selectOne(Wrappers.<KnowledgeTagEntity>lambdaQuery()
                .eq(KnowledgeTagEntity::getOwnerId, ownerId)
                .eq(KnowledgeTagEntity::getName, normalized));
        if (existing != null) return existing;
        KnowledgeTagEntity tag = new KnowledgeTagEntity();
        tag.ownerId = ownerId;
        tag.name = normalized;
        tag.createdAt = LocalDateTime.now();
        tagMapper.insert(tag);
        return tag;
    }

    public List<KnowledgeTagEntity> listTags(Long ownerId) {
        return tagMapper.selectList(Wrappers.<KnowledgeTagEntity>lambdaQuery()
                .eq(KnowledgeTagEntity::getOwnerId, ownerId)
                .orderByAsc(KnowledgeTagEntity::getName));
    }
}
