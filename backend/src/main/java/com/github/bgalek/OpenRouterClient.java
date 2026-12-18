package com.github.bgalek;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OpenRouterClient {
    private final RestClient restClient;
    private final String smallModel;
    private final String smartModel;

    public OpenRouterClient(URI baseUrl, String apiKey, String smallModel, String smartModel) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl.toString())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("HTTP-Referer", "https://hackmerlin.io")
                .defaultHeader("X-Title", "hackmerlin.io")
                .build();
        this.smallModel = smallModel;
        this.smartModel = smartModel;
    }

    public Optional<String> getChatCompletion(ModelTier tier, ChatPrompt prompt) {
        String model = switch (tier) {
            case SMALL -> smallModel;
            case SMART -> smartModel;
        };
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", prompt.messages());
        if (prompt.temperature() != null) {
            body.put("temperature", prompt.temperature());
        }
        ChatCompletionResponse response = restClient.post()
                .uri("/chat/completions")
                .body(body)
                .retrieve()
                .body(ChatCompletionResponse.class);
        if (response == null || response.choices() == null) {
            return Optional.empty();
        }
        return response.choices().stream()
                .map(Choice::message)
                .filter(message -> message != null && message.content() != null)
                .map(ChatMessage::content)
                .findFirst();
    }

    public enum ModelTier {
        SMALL,
        SMART
    }

    public record ChatPrompt(List<ChatMessage> messages, Double temperature) {
        public ChatPrompt(List<ChatMessage> messages) {
            this(messages, null);
        }
    }

    public record ChatMessage(String role, String content) {
        public static ChatMessage system(String content) {
            return new ChatMessage("system", content);
        }

        public static ChatMessage user(String content) {
            return new ChatMessage("user", content);
        }
    }

    private record ChatCompletionResponse(List<Choice> choices) {
    }

    private record Choice(ChatMessage message) {
    }
}
