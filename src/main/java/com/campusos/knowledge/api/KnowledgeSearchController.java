package com.campusos.knowledge.api;

import com.campusos.common.service.AuthenticatedUserService;
import com.campusos.knowledge.dto.DocumentResponse;
import com.campusos.knowledge.search.KnowledgeSearchService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeSearchController {
    private final KnowledgeSearchService searchService;
    private final AuthenticatedUserService users;

    public KnowledgeSearchController(KnowledgeSearchService searchService, AuthenticatedUserService users) {
        this.searchService = searchService; this.users = users;
    }

    @GetMapping("/search")
    public List<DocumentResponse> search(@RequestParam String q, Authentication authentication) {
        return searchService.search(users.require(authentication).getId(), q).stream().map(DocumentResponse::from).toList();
    }

    @GetMapping("/search/status")
    public Map<String, String> status() { return Map.of("provider", searchService.providerStatus()); }
}
