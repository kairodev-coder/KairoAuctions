package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.util.UUID;

public record ProxyBidResult(UUID winner, BigDecimal visibleBid, UUID outbidPlayer, boolean changedWinner) {
}
