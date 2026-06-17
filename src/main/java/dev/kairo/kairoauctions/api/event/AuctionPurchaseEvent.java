package dev.kairo.kairoauctions.api.event;

import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public final class AuctionPurchaseEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final UUID listingId;
    private final UUID buyerId;

    public AuctionPurchaseEvent(UUID listingId, UUID buyerId) {
        this.listingId = listingId;
        this.buyerId = buyerId;
    }

    public UUID listingId() {
        return listingId;
    }

    public UUID buyerId() {
        return buyerId;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
