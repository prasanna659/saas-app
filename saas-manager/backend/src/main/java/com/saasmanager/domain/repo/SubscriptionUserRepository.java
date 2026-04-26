package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.SubscriptionUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionUserRepository extends JpaRepository<SubscriptionUser, Long> {
  List<SubscriptionUser> findAllBySubscription_Id(Long subscriptionId);
  List<SubscriptionUser> findAllByUser_Id(Long userId);
  void deleteAllBySubscription_IdAndUser_Id(Long subscriptionId, Long userId);
}

