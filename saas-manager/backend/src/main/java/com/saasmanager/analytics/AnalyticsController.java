package com.saasmanager.analytics;

import com.saasmanager.analytics.dto.RoiRow;
import com.saasmanager.analytics.dto.SavingsOpportunity;
import com.saasmanager.analytics.dto.SpendSlice;
import com.saasmanager.analytics.dto.SpendTotalsResponse;
import com.saasmanager.analytics.dto.SpendTrendPoint;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
  private final AnalyticsService service;

  public AnalyticsController(AnalyticsService service) {
    this.service = service;
  }

  @GetMapping("/total-spend")
  public ResponseEntity<SpendTotalsResponse> totalSpend(@RequestParam(defaultValue = "USD") String currency) {
    return ResponseEntity.ok(service.totalSpend(currency));
  }

  @GetMapping("/spend-by-category")
  public ResponseEntity<List<SpendSlice>> spendByCategory() {
    return ResponseEntity.ok(service.spendByCategory());
  }

  @GetMapping("/spend-by-vendor")
  public ResponseEntity<List<SpendSlice>> spendByVendor() {
    return ResponseEntity.ok(service.spendByVendor());
  }

  @GetMapping("/spend-trend")
  public ResponseEntity<List<SpendTrendPoint>> trend() {
    return ResponseEntity.ok(service.spendTrend12m());
  }

  @GetMapping("/roi")
  public ResponseEntity<List<RoiRow>> roi() {
    return ResponseEntity.ok(service.roi());
  }

  @GetMapping("/savings-opportunities")
  public ResponseEntity<List<SavingsOpportunity>> savings() {
    return ResponseEntity.ok(service.savingsOpportunities());
  }
}

