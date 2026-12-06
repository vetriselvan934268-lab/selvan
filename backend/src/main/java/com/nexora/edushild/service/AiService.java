package com.nexora.edushild.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiService {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public AiService(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${app.ai.base-url}") String baseUrl,
            @Value("${app.ai.api-key}") String apiKey,
            @Value("${app.ai.model}") String model) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    public ApiDtos.AnswerResponse answer(String question) {
        if (!StringUtils.hasText(apiKey)) {
            throw new ApiException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "AI help is not configured yet. Ask your administrator for assistance.");
        }
        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "You are EduShild, a supportive study tutor. Explain concepts clearly, "
                                        + "encourage learning, and do not request or repeat personal student information."),
                        Map.of("role", "user", "content", question.trim())),
                "temperature", 0.4,
                "max_tokens", 700);
        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(JsonNode.class);
        JsonNode answer = response == null ? null : response.path("choices").path(0).path("message").path("content");
        if (answer == null || !answer.isTextual() || answer.asText().isBlank()) {
            throw new org.springframework.web.client.RestClientException("AI provider returned no answer.");
        }
        return new ApiDtos.AnswerResponse(answer.asText());
    }
}
