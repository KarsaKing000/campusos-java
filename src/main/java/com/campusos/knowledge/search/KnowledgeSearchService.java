package com.campusos.knowledge.search;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.knowledge.entity.KnowledgeDocumentEntity;
import com.campusos.knowledge.mapper.KnowledgeDocumentMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Service
public class KnowledgeSearchService {
    private final KnowledgeDocumentMapper documentMapper;
    private final String provider;
    private final String elasticsearchEndpoint;
    private final String index;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();

    public KnowledgeSearchService(KnowledgeDocumentMapper documentMapper,
                                  @Value("${campusos.search.provider:database}") String provider,
                                  @Value("${campusos.search.endpoint:http://localhost:9200}") String elasticsearchEndpoint,
                                  @Value("${campusos.search.index:campusos-knowledge}") String index) {
        this.documentMapper = documentMapper;
        this.provider = provider;
        this.elasticsearchEndpoint = elasticsearchEndpoint;
        this.index = index;
    }

    public List<KnowledgeDocumentEntity> search(Long ownerId, String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (normalized.isBlank()) return List.of();
        List<KnowledgeDocumentEntity> documents = documentMapper.selectList(Wrappers.<KnowledgeDocumentEntity>lambdaQuery()
                .eq(KnowledgeDocumentEntity::getOwnerId, ownerId));
        return documents.stream().filter(document ->
                (document.title != null && document.title.toLowerCase(Locale.ROOT).contains(normalized))
                        || (document.content != null && document.content.toLowerCase(Locale.ROOT).contains(normalized)))
                .sorted((left, right) -> Integer.compare(score(right, normalized), score(left, normalized)))
                .toList();
    }

    public String providerStatus() {
        if (!"elasticsearch".equalsIgnoreCase(provider)) return "database-fallback";
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(elasticsearchEndpoint + "/" + index))
                    .timeout(Duration.ofSeconds(1)).method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
            return httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() < 500
                    ? "elasticsearch" : "database-fallback";
        } catch (Exception ignored) {
            return "database-fallback";
        }
    }

    private int score(KnowledgeDocumentEntity document, String query) {
        int score = 0;
        if (document.title != null && document.title.toLowerCase(Locale.ROOT).contains(query)) score += 10;
        if (document.content != null && document.content.toLowerCase(Locale.ROOT).contains(query)) score += 1;
        return score;
    }
}
