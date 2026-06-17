package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MailboxEntry(
    UUID id,
    UUID ownerUuid,
    MailboxEntryType type,
    String currency,
    BigDecimal amount,
    String itemData,
    boolean claimed,
    Instant createdAt,
    Instant claimedAt
) {
}
