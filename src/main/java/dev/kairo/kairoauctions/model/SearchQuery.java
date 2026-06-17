package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;

public record SearchQuery(String text, String category, BigDecimal minPrice, BigDecimal maxPrice, AuctionType type, String seller) {
}
