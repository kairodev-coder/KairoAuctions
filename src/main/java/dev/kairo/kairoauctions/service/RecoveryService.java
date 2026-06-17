package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;

public final class RecoveryService {
    private final AuditService auditService;

    public RecoveryService(AuctionRepository repository, MailboxService mailboxService, AuditService auditService) {
        this.auditService = auditService;
    }

    public void recover() {
        auditService.record("RECOVERY_ACTION", null, null, null, java.math.BigDecimal.ZERO, "vault", "default");
    }
}
