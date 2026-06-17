package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public final class MarketHistoryService {
    private final AuctionRepository repository;

    public MarketHistoryService(AuctionRepository repository) {
        this.repository = repository;
    }

    public CompletableFuture<BigDecimal> averagePrice(String material) {
        return repository.averageSalePrice(material);
    }
}
