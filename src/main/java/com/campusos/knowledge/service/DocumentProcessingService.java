package com.campusos.knowledge.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class DocumentProcessingService {
    private final KnowledgeService knowledgeService;

    public DocumentProcessingService(KnowledgeService knowledgeService) { this.knowledgeService = knowledgeService; }

    @Async("aiTaskExecutor")
    public void process(Long documentId) {
        knowledgeService.updateStatus(documentId, "PROCESSING");
        try {
            Thread.sleep(50);
            knowledgeService.updateStatus(documentId, "READY");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            knowledgeService.updateStatus(documentId, "FAILED");
        }
    }
}
