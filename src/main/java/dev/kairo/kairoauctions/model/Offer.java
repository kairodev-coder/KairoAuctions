package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Offer(UUID id, UUID listingId, UUID buyerUuid, BigDecimal amount, String message, Instant expiresAt) {
}
