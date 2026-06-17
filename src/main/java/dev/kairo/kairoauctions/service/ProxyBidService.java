package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.model.ProxyBidResult;
import java.math.BigDecimal;
import java.util.UUID;

public final class ProxyBidService {
    public ProxyBidResult resolve(UUID currentBidder, BigDecimal currentVisible, BigDecimal currentMax, UUID challenger, BigDecimal challengerMax, BigDecimal increment) {
        if (currentBidder == null || currentMax.signum() <= 0) {
            return new ProxyBidResult(challenger, challengerMax, null, true);
        }
        int comparison = challengerMax.compareTo(currentMax);
        if (comparison > 0) {
            BigDecimal visible = currentMax.add(increment).min(challengerMax);
            return new ProxyBidResult(challenger, visible, currentBidder, true);
        }
        BigDecimal visible = challengerMax.add(increment).min(currentMax);
        return new ProxyBidResult(currentBidder, visible.max(currentVisible), challenger, false);
    }
}
