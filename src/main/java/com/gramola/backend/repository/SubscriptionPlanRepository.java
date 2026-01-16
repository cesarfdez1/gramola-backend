package com.gramola.backend.repository;

import com.gramola.backend.domain.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {

    List<SubscriptionPlan> findByActiveTrueOrderByIdAsc();

    Optional<SubscriptionPlan> findByCode(String code);
}
