package dev.kairo.kairoauctions.service;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kairo.kairoauctions.model.ProxyBidResult;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProxyBidServiceTest {
    private final ProxyBidService service = new ProxyBidService();

    @Test
    void existingHigherMaximumKeepsWinner() {
        UUID current = UUID.randomUUID();
        UUID challenger = UUID.randomUUID();
        ProxyBidResult result = service.resolve(current, new BigDecimal("100"), new BigDecimal("500"), challenger, new BigDecimal("250"), new BigDecimal("10"));
        assertThat(result.winner()).isEqualTo(current);
        assertThat(result.visibleBid()).isEqualByComparingTo("260");
        assertThat(result.outbidPlayer()).isEqualTo(challenger);
    }

    @Test
    void challengerHigherMaximumBecomesWinner() {
        UUID current = UUID.randomUUID();
        UUID challenger = UUID.randomUUID();
        ProxyBidResult result = service.resolve(current, new BigDecimal("100"), new BigDecimal("250"), challenger, new BigDecimal("500"), new BigDecimal("10"));
        assertThat(result.winner()).isEqualTo(challenger);
        assertThat(result.visibleBid()).isEqualByComparingTo("260");
        assertThat(result.outbidPlayer()).isEqualTo(current);
    }
}
