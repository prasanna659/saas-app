package com.saasmanager.ai;

import com.saasmanager.ai.dto.AiChatRequest;
import com.saasmanager.ai.dto.AiTextResponse;
import com.saasmanager.ai.dto.AnomalyDetectRequest;
import com.saasmanager.ai.dto.CategorizeRequest;
import com.saasmanager.ai.dto.OptimizeRequest;
import com.saasmanager.domain.model.AiSuggestion;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
public class AiController {
  private final AiService service;

  public AiController(AiService service) {
    this.service = service;
  }

  @PostMapping("/chat")
  public Mono<ResponseEntity<AiTextResponse>> chat(@Valid @RequestBody AiChatRequest req) {
    return service.chat(req.message()).map(t -> ResponseEntity.ok(new AiTextResponse(t)));
  }

  // Optional streaming endpoint used by the frontend chat UI
  @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Mono<String> chatStream(@Valid @RequestBody AiChatRequest req) {
    return service.chat(req.message()).map(text -> "data: " + text.replace("\n", "\\n") + "\n\n");
  }

  @PostMapping("/optimize")
  public Mono<ResponseEntity<List<AiSuggestion>>> optimize(@RequestBody(required = false) OptimizeRequest req) {
    boolean include = req != null && req.includeSpendHistory();
    return service.optimize(include).map(ResponseEntity::ok);
  }

  @PostMapping("/categorize")
  public Mono<ResponseEntity<AiTextResponse>> categorize(@Valid @RequestBody CategorizeRequest req) {
    return service.categorizeTool(req.toolName()).map(t -> ResponseEntity.ok(new AiTextResponse(t)));
  }

  @PostMapping("/anomaly-detect")
  public Mono<ResponseEntity<AiTextResponse>> anomaly(@Valid @RequestBody AnomalyDetectRequest req) {
    return service.anomalyDetect(req.subscriptionId()).map(t -> ResponseEntity.ok(new AiTextResponse(t)));
  }

  @GetMapping("/insights")
  public ResponseEntity<List<AiSuggestion>> insights() {
    return ResponseEntity.ok(service.latestInsights());
  }

  @GetMapping("/subscriptions/{id}/suggestions")
  public ResponseEntity<List<AiSuggestion>> forSub(@PathVariable Long id) {
    return ResponseEntity.ok(service.forSubscription(id));
  }
}

