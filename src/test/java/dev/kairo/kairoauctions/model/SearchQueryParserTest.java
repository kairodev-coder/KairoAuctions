package dev.kairo.kairoauctions.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SearchQueryParserTest {
    @Test
    void searchQueryCarriesFilters() {
        SearchQuery query = new SearchQuery("diamond", "resources", new BigDecimal("10"), new BigDecimal("100"), AuctionType.FIXED_PRICE, "Kairo");
        assertThat(query.text()).isEqualTo("diamond");
        assertThat(query.category()).isEqualTo("resources");
        assertThat(query.type()).isEqualTo(AuctionType.FIXED_PRICE);
    }
}
