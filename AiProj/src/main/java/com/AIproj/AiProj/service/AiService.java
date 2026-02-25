package com.AIproj.AiProj.service;

import com.AIproj.AiProj.dto.AiRequest;
import com.AIproj.AiProj.dto.AiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Arrays;
import java.util.Map;

@Service
public class AiService {

    @Value("${ai.use-mock:true}")
    private boolean useMock;

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-4o-mini}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    // ─── Public Methods ───────────────────────────────────────────────────────

    public AiResponse improve(AiRequest request) {
        String prompt = "Rewrite the following article content to be clearer, " +
                "more concise, grammatically correct, and professional. " +
                "Keep the same meaning but improve the writing quality:\n\n" + request.getContent();
        String result = useMock ? mockImprove(request.getContent()) : callOpenAI(prompt);
        return AiResponse.builder().action("IMPROVE").result(result).build();
    }

    public AiResponse summarize(AiRequest request) {
        String prompt = "Write a concise 2-3 sentence summary of the following article content. " +
                "The summary should capture the main points clearly:\n\n" + request.getContent();
        String result = useMock ? mockSummarize(request.getContent()) : callOpenAI(prompt);
        return AiResponse.builder().action("SUMMARIZE").result(result).build();
    }

    public AiResponse suggestTags(AiRequest request) {
        String prompt = "Based on the following article content, suggest exactly 5 relevant tags " +
                "as a comma-separated list (lowercase, no spaces, use hyphens). " +
                "Only return the tags, nothing else:\n\n" + request.getContent();

        if (useMock) {
            return AiResponse.builder()
                    .action("SUGGEST_TAGS")
                    .suggestedTags(mockTags(request.getContent()))
                    .build();
        }

        String raw = callOpenAI(prompt);
        List<String> tags = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .toList();
        return AiResponse.builder().action("SUGGEST_TAGS").suggestedTags(tags).build();
    }

    // ─── Real OpenAI Call ─────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private String callOpenAI(String userPrompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system",
                                "content", "You are a helpful assistant for a technical article writing platform."),
                        Map.of("role", "user", "content", userPrompt)),
                "max_tokens", 1000,
                "temperature", 0.7);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_URL, entity, Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return message.get("content").toString().trim();
        } catch (Exception e) {
            // Fallback to mock if OpenAI fails
            return "⚠️ AI temporarily unavailable. Error: " + e.getMessage();
        }
    }

    // ─── Mock Fallbacks ───────────────────────────────────────────────────────

    private String mockImprove(String content) {
        if (content == null || content.isBlank())
            return "Please provide some content to improve.";
        return "✨ [AI Improved]\n\n" + content.trim() +
                "\n\n[Enhanced for clarity and grammar by AI assistant.]";
    }

    private String mockSummarize(String content) {
        if (content == null || content.isBlank())
            return "No content to summarize.";
        String trimmed = content.trim();
        int end = Math.min(trimmed.length(), 200);
        return "📝 " + trimmed.substring(0, end).replaceAll("\\s+", " ")
                + (trimmed.length() > 200 ? "..." : "");
    }

    private List<String> mockTags(String content) {
        if (content == null)
            return List.of("general");
        String lower = content.toLowerCase();
        return List.of(
                lower.contains("java") ? "java" : "programming",
                lower.contains("spring") ? "spring-boot" : "backend",
                lower.contains("react") ? "react" : "frontend",
                lower.contains("ai") || lower.contains("machine") ? "ai" : "tech",
                "tutorial");
    }
}
