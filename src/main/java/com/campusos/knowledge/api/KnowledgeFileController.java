package com.campusos.knowledge.api;

import com.campusos.common.service.AuthenticatedUserService;
import com.campusos.knowledge.dto.DocumentResponse;
import com.campusos.knowledge.entity.KnowledgeDocumentEntity;
import com.campusos.knowledge.service.KnowledgeService;
import com.campusos.knowledge.service.DocumentProcessingService;
import com.campusos.knowledge.storage.ObjectStorageService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeFileController {
    private final KnowledgeService knowledgeService;
    private final AuthenticatedUserService authenticatedUserService;
    private final ObjectStorageService storageService;
    private final DocumentProcessingService processingService;
    private final String storageProvider;

    public KnowledgeFileController(KnowledgeService knowledgeService,
                                   AuthenticatedUserService authenticatedUserService,
                                   ObjectStorageService storageService,
                                   DocumentProcessingService processingService,
                                   @Value("${campusos.storage.provider:local}") String storageProvider) {
        this.knowledgeService = knowledgeService;
        this.authenticatedUserService = authenticatedUserService;
        this.storageService = storageService;
        this.processingService = processingService;
        this.storageProvider = storageProvider;
    }

    @PostMapping("/documents/upload")
    public DocumentResponse upload(@RequestParam @NotBlank String title,
                                   @RequestParam MultipartFile file,
                                   Authentication authentication) {
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file must not be empty");
        if (file.getSize() > 10 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "file is larger than 10MB");
        Long ownerId = authenticatedUserService.require(authentication).getId();
        String key = ownerId + "/" + UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
        try {
            storageService.put(key, file);
            String content = extractText(file);
            KnowledgeDocumentEntity document = knowledgeService.createDocument(ownerId, title, content,
                    file.getOriginalFilename(), file.getContentType(), storageProvider + ":" + key);
            if (!isText(file.getContentType())) processingService.process(document.id);
            return DocumentResponse.from(document);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "file storage failed", exception);
        }
    }

    private boolean isText(String contentType) {
        String type = contentType == null ? "" : contentType.toLowerCase();
        return type.contains("text") || type.contains("markdown") || type.contains("json");
    }

    private String extractText(MultipartFile file) throws IOException {
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (type.contains("text") || type.contains("markdown") || type.contains("json")) {
            return new String(file.getBytes());
        }
        return "Uploaded binary document. Text extraction is queued for the T20 processing pipeline.";
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) return "upload.bin";
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
