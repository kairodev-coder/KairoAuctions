package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class WatchlistService {
    private final AuctionRepository repository;

    public WatchlistService(AuctionRepository repository) {
        this.repository = repository;
    }

    public CompletableFuture<Boolean> toggle(UUID player, UUID listing) {
        return repository.toggleWatch(player, listing);
    }
}
