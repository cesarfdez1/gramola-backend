package com.gramola.backend.repository;

import com.gramola.backend.domain.BarPlaybackState;
import com.gramola.backend.domain.BarUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BarPlaybackStateRepository extends JpaRepository<BarPlaybackState, Long> {
    Optional<BarPlaybackState> findByBar(BarUser bar);
}
