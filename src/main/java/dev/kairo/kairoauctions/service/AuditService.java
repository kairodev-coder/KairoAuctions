package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import java.math.BigDecimal;
import java.util.UUID;

public final class AuditService {
    private final AuctionRepository repository;

    public AuditService(AuctionRepository repository) {
        this.repository = repository;
    }

    public void record(String action, UUID actor, UUID target, UUID listingId, BigDecimal amount, String currency, String serverId) {
        repository.audit(action, actor, target, listingId, amount, currency, "{}", serverId);
    }
}
