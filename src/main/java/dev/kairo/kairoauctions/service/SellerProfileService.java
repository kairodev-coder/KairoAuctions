package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import java.util.List;

public final class SellerProfileService {
    public SellerProfileService(AuctionRepository repository) {
    }

    public double rating(List<Integer> ratings) {
        if (ratings.isEmpty()) {
            return 0.0;
        }
        return ratings.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }
}
