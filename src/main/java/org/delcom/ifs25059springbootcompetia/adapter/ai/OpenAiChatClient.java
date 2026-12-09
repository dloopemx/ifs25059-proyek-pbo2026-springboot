package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small HTTP client for any OpenAI-compatible chat completion API.
 * Configuration comes from OPENAI_ENDPOINT, OPENAI_KEY and OPENAI_MODEL
 * (the older COMPETIA_AI_* names are still accepted as fallback).
 */
@Component
public class OpenAiChatClient {
    static final String DEFAULT_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    static final String DEFAULT_MODEL = "gpt-4o-mini";
    private static final String CHAT_PATH = "/chat/completions";

    private final ObjectMapper mapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public OpenAiChatClient(ObjectMapper mapper,
            @Value("${OPENAI_ENDPOINT:${COMPETIA_AI_ENDPOINT:}}") String endpoint,
            @Value("${OPENAI_KEY:${COMPETIA_AI_KEY:}}") String apiKey,
            @Value("${OPENAI_MODEL:${COMPETIA_AI_MODEL:}}") String model) {
        this.mapper = mapper;
        this.endpoint = normalizeEndpoint(endpoint);
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null || model.isBlank() ? DEFAULT_MODEL : model.trim();
    }

    /** Accepts a full URL (.../chat/completions) or a base URL (.../v1). */
    static String normalizeEndpoint(String configured) {
        String value = configured == null ? "" : configured.trim();
        if (value.isEmpty()) return DEFAULT_ENDPOINT;
        String base = value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
        return base.endsWith(CHAT_PATH) ? base : base + CHAT_PATH;
    }

    public boolean isConfigured() { return !apiKey.isEmpty(); }
    public String getEndpoint() { return endpoint; }
    public String getModel() { return model; }

    /** Sends one system + user message pair and returns the assistant text. */
    public String complete(String systemPrompt, String userPrompt, double temperature, Duration timeout) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("temperature", temperature);
        payload.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)));
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .timeout(timeout)
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
                .build();
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            throw new AiProviderException(-1, "Penyedia AI tidak dapat dihubungi.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AiProviderException(-1, "Permintaan ke penyedia AI dibatalkan.", exception);
        }
        if (response.statusCode() != 200) {
            throw new AiProviderException(response.statusCode(),
                    "Penyedia AI mengembalikan HTTP " + response.statusCode() + ".");
        }
        String text = mapper.readTree(response.body())
                .path("choices").path(0).path("message").path("content").asString("").trim();
        if (text.isEmpty()) throw new AiProviderException(response.statusCode(), "Respons AI kosong.");
        return text;
    }
}
