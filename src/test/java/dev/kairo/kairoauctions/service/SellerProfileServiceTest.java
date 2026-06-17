package dev.kairo.kairoauctions.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SellerProfileServiceTest {
    @Test
    void averagesRatings() {
        SellerProfileService service = new SellerProfileService(null);
        assertThat(service.rating(List.of(5, 4, 3))).isEqualTo(4.0);
    }
}
