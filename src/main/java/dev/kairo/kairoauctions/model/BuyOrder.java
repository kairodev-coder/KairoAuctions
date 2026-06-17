package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BuyOrder(UUID id, UUID buyerUuid, String material, int quantityRemaining, BigDecimal unitPrice, String currency, String fingerprint, Instant expiresAt) {
}
