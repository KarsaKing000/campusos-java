package com.campusos.ai.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.ai.entity.AiTaskEntity;
import com.campusos.ai.mapper.AiTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AiTaskService {
    private final AiTaskMapper mapper;
    private final AiTaskDispatcher dispatcher;

    public AiTaskService(AiTaskMapper mapper, AiTaskDispatcher dispatcher) { this.mapper = mapper; this.dispatcher = dispatcher; }

    @Transactional
    public AiTaskEntity submit(Long ownerId, String taskType, String inputText) {
        String normalizedType = taskType.trim().toUpperCase();
        if (!List.of("STUDY_SUMMARY", "JD_ANALYSIS", "RESUME_OPTIMIZATION").contains(normalizedType)) {
            throw new IllegalArgumentException("Unsupported AI task type: " + taskType);
        }
        AiTaskEntity task = new AiTaskEntity();
        task.ownerId = ownerId; task.taskType = normalizedType; task.inputText = inputText;
        task.status = "PENDING"; task.createdAt = LocalDateTime.now(); task.updatedAt = task.createdAt;
        mapper.insert(task);
        Long taskId = task.id;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { dispatcher.dispatch(taskId); }
            });
        } else {
            dispatcher.dispatch(taskId);
        }
        return task;
    }

    public AiTaskEntity getOwned(Long ownerId, Long id) {
        return mapper.selectOne(Wrappers.<AiTaskEntity>lambdaQuery().eq(AiTaskEntity::getId, id).eq(AiTaskEntity::getOwnerId, ownerId));
    }

    public List<AiTaskEntity> listOwned(Long ownerId) {
        return mapper.selectList(Wrappers.<AiTaskEntity>lambdaQuery().eq(AiTaskEntity::getOwnerId, ownerId)
                .orderByDesc(AiTaskEntity::getCreatedAt));
    }
}
