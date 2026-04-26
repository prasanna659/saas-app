package com.saasmanager.ai;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class AiRateLimiter {
  private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

  public boolean tryConsume(String key) {
    Bucket b = buckets.computeIfAbsent(key, k -> newBucket());
    return b.tryConsume(1);
  }

  private Bucket newBucket() {
    Bandwidth limit = Bandwidth.classic(20, Refill.greedy(20, Duration.ofMinutes(1)));
    return Bucket4j.builder().addLimit(limit).build();
  }
}

