package dev.kairo.kairoauctions.api.event;

import dev.kairo.kairoauctions.model.AuctionListing;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public final class AuctionListingCreateEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final AuctionListing listing;
    private boolean cancelled;

    public AuctionListingCreateEvent(AuctionListing listing) {
        this.listing = listing;
    }

    public AuctionListing listing() {
        return listing;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
