package com.gramola.backend.repository;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.SongRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SongRequestRepository extends JpaRepository<SongRequest, Long> {

    Optional<SongRequest> findByProviderSessionId(String providerSessionId);

    List<SongRequest> findTop20ByBarOrderByIdDesc(BarUser bar);

    List<SongRequest> findByBarAndStatusOrderByIdAsc(BarUser bar, SongRequest.Status status);

    Optional<SongRequest> findFirstByBarAndStatus(BarUser bar, SongRequest.Status status);

    Optional<SongRequest> findFirstByBarAndStatusOrderByIdAsc(BarUser bar, SongRequest.Status status);

    List<SongRequest> findTop20ByBarAndStatusOrderByPlayedAtDesc(BarUser bar, SongRequest.Status status);
}
