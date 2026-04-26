package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.AiSuggestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiSuggestionRepository extends JpaRepository<AiSuggestion, Long> {
  List<AiSuggestion> findTop10ByOrganization_IdOrderByCreatedAtDesc(Long orgId);
  List<AiSuggestion> findAllByOrganization_IdAndRelatedSubscription_IdOrderByCreatedAtDesc(Long orgId, Long subscriptionId);
}

