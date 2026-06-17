package dev.kairo.kairoauctions.api;

import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.SearchQuery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface AuctionProvider {
    CompletableFuture<Optional<AuctionListing>> findListing(UUID id);

    CompletableFuture<List<AuctionListing>> searchListings(SearchQuery query, int page);
}
