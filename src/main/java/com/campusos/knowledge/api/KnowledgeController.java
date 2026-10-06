package com.campusos.knowledge.api;

import com.campusos.common.service.AuthenticatedUserService;
import com.campusos.knowledge.dto.CreateDocumentRequest;
import com.campusos.knowledge.dto.DocumentResponse;
import com.campusos.knowledge.dto.TagRequest;
import com.campusos.knowledge.dto.TagResponse;
import com.campusos.knowledge.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
    private final KnowledgeService knowledgeService;
    private final AuthenticatedUserService authenticatedUserService;

    public KnowledgeController(KnowledgeService knowledgeService, AuthenticatedUserService authenticatedUserService) {
        this.knowledgeService = knowledgeService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse create(@Valid @RequestBody CreateDocumentRequest request, Authentication authentication) {
        Long ownerId = authenticatedUserService.require(authentication).getId();
        return DocumentResponse.from(knowledgeService.createDocument(ownerId, request.title(), request.content(), null, null, null));
    }

    @GetMapping("/documents")
    public List<DocumentResponse> list(Authentication authentication) {
        Long ownerId = authenticatedUserService.require(authentication).getId();
        return knowledgeService.listDocuments(ownerId).stream().map(DocumentResponse::from).toList();
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse createTag(@Valid @RequestBody TagRequest request, Authentication authentication) {
        Long ownerId = authenticatedUserService.require(authentication).getId();
        return TagResponse.from(knowledgeService.createTag(ownerId, request.name()));
    }

    @GetMapping("/tags")
    public List<TagResponse> listTags(Authentication authentication) {
        Long ownerId = authenticatedUserService.require(authentication).getId();
        return knowledgeService.listTags(ownerId).stream().map(TagResponse::from).toList();
    }
}
