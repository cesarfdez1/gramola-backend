package com.gramola.backend.repository;

import com.gramola.backend.domain.BarSubscription;
import com.gramola.backend.domain.BarUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BarSubscriptionRepository extends JpaRepository<BarSubscription, Long> {

    Optional<BarSubscription> findByProviderSessionId(String providerSessionId);

    Optional<BarSubscription> findTopByBarOrderByIdDesc(BarUser bar);
}
