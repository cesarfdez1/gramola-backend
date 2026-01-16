package com.gramola.backend.controller;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.SongRequest;
import com.gramola.backend.dto.CreateCheckoutResponse;
import com.gramola.backend.dto.CreateSongCheckoutRequest;
import com.gramola.backend.dto.SongRequestDto;
import com.gramola.backend.repository.BarUserRepository;
import com.gramola.backend.repository.SongRequestRepository;
import com.gramola.backend.service.SongPaymentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class SongRequestController {

    private final BarUserRepository barRepo;
    private final SongRequestRepository reqRepo;
    private final SongPaymentService songPaymentService;

    public SongRequestController(BarUserRepository barRepo, SongRequestRepository reqRepo, SongPaymentService songPaymentService) {
        this.barRepo = barRepo;
        this.reqRepo = reqRepo;
        this.songPaymentService = songPaymentService;
    }

    @PostMapping("/checkout")
    public CreateCheckoutResponse createSongCheckout(@RequestBody CreateSongCheckoutRequest req, Authentication auth) {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        if (!bar.isPaid() || !bar.isEnabled()) {
            throw new RuntimeException("Bar subscription not active");
        }

        String url = songPaymentService.createSongCheckout(bar, req);
        return new CreateCheckoutResponse(url);
    }

    @GetMapping("/queue")
    public List<SongRequestDto> queue(Authentication auth) {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        // devolvemos las ultimas 20 para UI (incluyendo played para histórico corto)
        return reqRepo.findTop20ByBarOrderByIdDesc(bar).stream()
                .map(r -> new SongRequestDto(
                        r.getId(),
                        r.getTrackName(),
                        r.getTrackArtist(),
                        r.getTrackUri(),
                        r.getStatus().name(),
                        r.getCreatedAt(),
                        r.getPaidAt(),
                        r.getPlayedAt()
                ))
                .toList();
    }

    // Simulación: marcar el primero PAID como PLAYED
    @PostMapping("/play-next")
    public SongRequestDto playNext(Authentication auth) {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        var pending = reqRepo.findByBarAndStatusOrderByIdAsc(bar, SongRequest.Status.PAID);
        if (pending.isEmpty()) throw new RuntimeException("No paid songs in queue");

        SongRequest next = pending.get(0);
        next.setStatus(SongRequest.Status.PLAYED);
        next.setPlayedAt(LocalDateTime.now());
        reqRepo.save(next);

        return new SongRequestDto(
                next.getId(),
                next.getTrackName(),
                next.getTrackArtist(),
                next.getTrackUri(),
                next.getStatus().name(),
                next.getCreatedAt(),
                next.getPaidAt(),
                next.getPlayedAt()
        );
    }
}
