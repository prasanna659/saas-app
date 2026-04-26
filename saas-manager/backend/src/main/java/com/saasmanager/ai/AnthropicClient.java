package com.saasmanager.ai;

import com.saasmanager.config.AppProperties;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class AnthropicClient {
  private final WebClient webClient;
  private final AppProperties props;

  public AnthropicClient(AppProperties props) {
    this.props = props;
    this.webClient = WebClient.builder()
        .baseUrl(props.getAnthropic().getBaseUrl())
        .defaultHeader("anthropic-version", "2023-06-01")
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build();
  }

  public Mono<String> message(String system, String userMessage) {
    String apiKey = props.getAnthropic().getApiKey();
    if (apiKey == null || apiKey.isBlank()) {
      return Mono.just("Anthropic API key is not configured. Set ANTHROPIC_API_KEY in .env.");
    }

    Map<String, Object> body = Map.of(
        "model", props.getAnthropic().getModel(),
        "max_tokens", 800,
        "temperature", 0.2,
        "system", system,
        "messages", new Object[] { Map.of("role", "user", "content", userMessage) }
    );

    return webClient.post()
        .uri("/v1/messages")
        .header("x-api-key", apiKey)
        .bodyValue(body)
        .retrieve()
        .bodyToMono(Map.class)
        .timeout(Duration.ofSeconds(45))
        .map(resp -> {
          Object content = resp.get("content");
          if (content instanceof java.util.List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> first) {
            Object text = first.get("text");
            if (text != null) return String.valueOf(text);
          }
          return String.valueOf(resp);
        });
  }
}

