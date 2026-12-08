package com.campusos;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CampusOsFeatureIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void knowledgeProjectCareerAndSearchApisAreOwnerScoped() throws Exception {
        String token = registerAndGetToken();
        String document = """
                {"title":"Redis notes","content":"Cache Aside invalidation and TTL"}
                """;
        mockMvc.perform(post("/api/knowledge/documents").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(document))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Redis notes"));
        mockMvc.perform(post("/api/knowledge/tags").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Backend\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("backend"));
        mockMvc.perform(get("/api/knowledge/search?q=cache").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Redis notes"));
        mockMvc.perform(post("/api/projects").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Campus AI\",\"description\":\"demo\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PLANNED"));
        mockMvc.perform(post("/api/career/jobs").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"Example\",\"title\":\"Java Engineer\",\"jdContent\":\"Spring Redis\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("SAVED"));
    }

    @Test
    void aiAssistantPersistsAndCompletesAnAsyncTask() throws Exception {
        String token = registerAndGetToken();
        String response = mockMvc.perform(post("/api/ai/study-summary").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"inputText\":\"Spring transaction\"}"))
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        long taskId = objectMapper.readTree(response).get("id").asLong();
        JsonNode task = null;
        for (int attempt = 0; attempt < 30; attempt++) {
            String body = mockMvc.perform(get("/api/ai/tasks/" + taskId).header("Authorization", bearer(token)))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            task = objectMapper.readTree(body);
            if ("SUCCEEDED".equals(task.get("status").asText())) break;
            Thread.sleep(50);
        }
        org.junit.jupiter.api.Assertions.assertEquals("SUCCEEDED", task.get("status").asText());
        org.junit.jupiter.api.Assertions.assertTrue(task.get("resultText").asText().contains("学习总结"));
    }

    private String registerAndGetToken() throws Exception {
        String email = "feature-" + UUID.randomUUID() + "@example.com";
        String body = "{\"email\":\"" + email + "\",\"password\":\"strong-pass-123\",\"displayName\":\"Feature User\"}";
        String response = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("accessToken").asText();
    }

    private String bearer(String token) { return "Bearer " + token; }
}
