package com.campusos.project.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.project.entity.CampusProjectEntity;
import com.campusos.project.mapper.CampusProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectService {
    private final CampusProjectMapper mapper;

    public ProjectService(CampusProjectMapper mapper) { this.mapper = mapper; }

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
        return project;
    }

    public List<CampusProjectEntity> list(Long ownerId) {
        return mapper.selectList(Wrappers.<CampusProjectEntity>lambdaQuery()
                .eq(CampusProjectEntity::getOwnerId, ownerId)
                .orderByDesc(CampusProjectEntity::getCreatedAt));
    }
}
