package com.saasmanager.alert;

import com.saasmanager.domain.model.Alert;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
  private final AlertService service;

  public AlertController(AlertService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<Alert>> unread() {
    return ResponseEntity.ok(service.unread());
  }

  @PatchMapping("/{id}/read")
  public ResponseEntity<Void> read(@PathVariable Long id) {
    service.markRead(id);
    return ResponseEntity.noContent().build();
  }
}

