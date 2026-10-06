package com.campusos.project.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.project.entity.CampusProjectEntity;
import com.campusos.project.mapper.CampusProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusos.infra.cache.CacheAsideService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectService {
    private final CampusProjectMapper mapper;
    private final CacheAsideService cache;
    private final ObjectMapper objectMapper;

    public ProjectService(CampusProjectMapper mapper, CacheAsideService cache, ObjectMapper objectMapper) {
        this.mapper = mapper; this.cache = cache; this.objectMapper = objectMapper;
    }

    @Transactional
    public CampusProjectEntity create(Long ownerId, String name, String description, String status,
                                      java.time.LocalDate startedAt, java.time.LocalDate endedAt) {
        LocalDateTime now = LocalDateTime.now();
        CampusProjectEntity project = new CampusProjectEntity();
        project.ownerId = ownerId;
        project.name = name.trim();
        project.description = description == null ? "" : description;
        project.status = status == null || status.isBlank() ? "PLANNED" : status.toUpperCase();
        project.startedAt = startedAt;
        project.endedAt = endedAt;
        project.createdAt = now;
        project.updatedAt = now;
        mapper.insert(project);
        cache.evict("campusos:projects:" + ownerId);
        return project;
    }

    public List<CampusProjectEntity> list(Long ownerId) {
        try {
            String json = cache.getOrLoad("campusos:projects:" + ownerId, () -> {
                try {
                    return objectMapper.writeValueAsString(mapper.selectList(Wrappers.<CampusProjectEntity>lambdaQuery()
                            .eq(CampusProjectEntity::getOwnerId, ownerId).orderByDesc(CampusProjectEntity::getCreatedAt)));
                } catch (Exception exception) { throw new IllegalStateException("project cache serialization failed", exception); }
            }, java.time.Duration.ofMinutes(5));
            return objectMapper.readValue(json, new TypeReference<>() { });
        } catch (Exception exception) {
            return mapper.selectList(Wrappers.<CampusProjectEntity>lambdaQuery().eq(CampusProjectEntity::getOwnerId, ownerId)
                    .orderByDesc(CampusProjectEntity::getCreatedAt));
        }
    }
}
