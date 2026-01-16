package com.gramola.backend.service;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.SongRequest;
import com.gramola.backend.dto.CreateSongCheckoutRequest;
import com.gramola.backend.repository.SongRequestRepository;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SongPaymentService {

    private final SongRequestRepository reqRepo;

    @Value("${app.front.song-success-url}")
    private String songSuccessUrl;

    @Value("${app.front.song-cancel-url}")
    private String songCancelUrl;

    // precio fijo por canción (en céntimos)
    @Value("${app.song.price-cents:100}")
    private long songPriceCents;

    @Value("${app.song.currency:eur}")
    private String currency;

    public SongPaymentService(SongRequestRepository reqRepo) {
        this.reqRepo = reqRepo;
    }

    @Transactional
    public String createSongCheckout(BarUser bar, CreateSongCheckoutRequest req) {
        if (req.getTrackUri() == null || req.getTrackUri().isBlank())
            throw new RuntimeException("trackUri is required");
        if (req.getTrackName() == null || req.getTrackName().isBlank())
            throw new RuntimeException("trackName is required");
        if (req.getTrackArtist() == null || req.getTrackArtist().isBlank())
            throw new RuntimeException("trackArtist is required");

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(songSuccessUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(songCancelUrl)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency(currency)
                                                .setUnitAmount(songPriceCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Canción: " + req.getTrackName() + " - " + req.getTrackArtist())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .putMetadata("barId", String.valueOf(bar.getId()))
                .putMetadata("type", "SONG")
                .build();

        try {
            Session session = Session.create(params);

            SongRequest sr = new SongRequest();
            sr.setBar(bar);
            sr.setTrackUri(req.getTrackUri());
            sr.setTrackName(req.getTrackName());
            sr.setTrackArtist(req.getTrackArtist());
            sr.setStatus(SongRequest.Status.PENDING_PAYMENT);
            sr.setProviderSessionId(session.getId());
            reqRepo.save(sr);

            return session.getUrl();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot create song checkout: " + ex.getMessage());
        }
    }

    @Transactional
    public void markPaidBySessionId(String sessionId) {
        SongRequest sr = reqRepo.findByProviderSessionId(sessionId).orElse(null);
        if (sr == null) return;

        if (sr.getStatus() == SongRequest.Status.PAID) return;

        sr.setStatus(SongRequest.Status.PAID);
        sr.setPaidAt(LocalDateTime.now());
        reqRepo.save(sr);
    }
}
