package com.campusos.ai.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class AgentResearcherClient {
    private final String baseUrl;
    private final ObjectMapper objectMapper;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

    public AgentResearcherClient(@Value("${campusos.ai.agent-researcher-url:}") String baseUrl,
                                 ObjectMapper objectMapper) {
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim();
        this.objectMapper = objectMapper;
    }

    public String execute(String taskType, String input) throws IOException, InterruptedException {
        if (baseUrl.isBlank()) return localFallback(taskType, input);
        String payload = objectMapper.writeValueAsString(java.util.Map.of("task", taskType + ": " + input));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/research"))
                .timeout(Duration.ofMinutes(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8)).build();
        HttpResponse<java.io.InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() >= 400) throw new IOException("Agent Researcher returned HTTP " + response.statusCode());
        String answer = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data:")) continue;
                JsonNode event = objectMapper.readTree(line.substring(5).trim());
                if ("run.completed".equals(event.path("type").asText())) answer = event.path("answer").asText();
                if ("run.failed".equals(event.path("type").asText())) throw new IOException(event.path("error").asText());
            }
        }
        if (answer == null || answer.isBlank()) throw new IOException("Agent Researcher returned no final answer");
        return answer;
    }

    private String localFallback(String taskType, String input) {
        return switch (taskType.toUpperCase()) {
            case "STUDY_SUMMARY" -> "学习总结\n\n主题：" + input + "\n\n- 提炼核心概念\n- 记录关键证据\n- 制定下一步复习行动";
            case "JD_ANALYSIS" -> "JD 分析\n\n" + input + "\n\n匹配维度：技术栈、项目证据、沟通协作。建议为每项要求准备一个 STAR 案例。";
            case "RESUME_OPTIMIZATION" -> "简历优化建议\n\n" + input + "\n\n- 用结果指标替代职责描述\n- 保留与目标岗位直接相关的技术细节\n- 为每个项目补充可验证的工程证据";
            default -> "AI 任务已完成：" + input;
        };
    }
}
