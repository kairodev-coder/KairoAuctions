package dev.kairo.kairoauctions.database.repository;

import dev.kairo.kairoauctions.database.DatabaseManager;
import dev.kairo.kairoauctions.database.TransactionExecutor;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.AuctionStatus;
import dev.kairo.kairoauctions.model.AuctionType;
import dev.kairo.kairoauctions.model.BuyOrder;
import dev.kairo.kairoauctions.model.MailboxEntry;
import dev.kairo.kairoauctions.model.MailboxEntryType;
import dev.kairo.kairoauctions.model.Offer;
import dev.kairo.kairoauctions.model.SearchQuery;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class AuctionRepository {
    private final DatabaseManager database;

    public AuctionRepository(DatabaseManager database) {
        this.database = database;
    }

    public CompletableFuture<Void> insertListing(AuctionListing listing) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO listings(id, seller_uuid, seller_name, type, status, item_data, item_fingerprint, material, category, currency, unit_price, quantity_total, quantity_remaining, allow_partial, created_at, expires_at, version, highest_bidder_uuid, highest_bid, proxy_max, bid_count, views)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                     """)) {
                bindListing(statement, listing);
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Optional<AuctionListing>> findListing(UUID id) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("SELECT * FROM listings WHERE id = ?")) {
                statement.setString(1, id.toString());
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return Optional.of(readListing(result));
                    }
                    return Optional.empty();
                }
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<List<AuctionListing>> search(SearchQuery query, int page, int pageSize) {
        return CompletableFuture.supplyAsync(() -> {
            List<Object> parameters = new ArrayList<>();
            StringBuilder sql = new StringBuilder("SELECT * FROM listings WHERE status = 'ACTIVE'");
            if (query.category() != null && !query.category().isBlank()) {
                sql.append(" AND category = ?");
                parameters.add(query.category());
            }
            if (query.type() != null) {
                sql.append(" AND type = ?");
                parameters.add(query.type().name());
            }
            if (query.minPrice() != null) {
                sql.append(" AND unit_price >= ?");
                parameters.add(query.minPrice());
            }
            if (query.maxPrice() != null) {
                sql.append(" AND unit_price <= ?");
                parameters.add(query.maxPrice());
            }
            if (query.seller() != null && !query.seller().isBlank()) {
                sql.append(" AND lower(seller_name) = ?");
                parameters.add(query.seller().toLowerCase());
            }
            if (query.text() != null && !query.text().isBlank()) {
                sql.append(" AND (lower(material) LIKE ? OR lower(item_fingerprint) LIKE ?)");
                String like = "%" + query.text().toLowerCase() + "%";
                parameters.add(like);
                parameters.add(like);
            }
            sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
            parameters.add(pageSize);
            parameters.add(Math.max(0, page) * pageSize);
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < parameters.size(); i++) {
                    statement.setObject(i + 1, parameters.get(i));
                }
                try (ResultSet result = statement.executeQuery()) {
                    List<AuctionListing> listings = new ArrayList<>();
                    while (result.next()) {
                        listings.add(readListing(result));
                    }
                    return listings;
                }
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Optional<AuctionListing>> reservePurchase(UUID listingId, int amount) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection()) {
                return TransactionExecutor.run(connection, transactional -> {
                    AuctionListing listing = findListingForUpdate(transactional, listingId).orElse(null);
                    if (listing == null || listing.status() != AuctionStatus.ACTIVE || listing.quantityRemaining() < amount) {
                        return Optional.empty();
                    }
                    int remaining = listing.quantityRemaining() - amount;
                    AuctionStatus nextStatus = remaining == 0 ? AuctionStatus.SOLD : AuctionStatus.ACTIVE;
                    try (PreparedStatement update = transactional.prepareStatement("""
                        UPDATE listings SET quantity_remaining = ?, status = ?, version = version + 1 WHERE id = ? AND version = ? AND quantity_remaining >= ? AND status = 'ACTIVE'
                        """)) {
                        update.setInt(1, remaining);
                        update.setString(2, nextStatus.name());
                        update.setString(3, listingId.toString());
                        update.setLong(4, listing.version());
                        update.setInt(5, amount);
                        if (update.executeUpdate() != 1) {
                            return Optional.empty();
                        }
                    }
                    return Optional.of(listing);
                });
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Boolean> cancelListing(UUID listingId, UUID sellerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("UPDATE listings SET status = 'CANCELLED', version = version + 1 WHERE id = ? AND seller_uuid = ? AND status = 'ACTIVE'")) {
                statement.setString(1, listingId.toString());
                statement.setString(2, sellerUuid.toString());
                return statement.executeUpdate() == 1;
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> addMailbox(MailboxEntry entry) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO mailbox_entries(id, owner_uuid, type, currency, amount, item_data, claimed, created_at, claimed_at)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                     """)) {
                statement.setString(1, entry.id().toString());
                statement.setString(2, entry.ownerUuid().toString());
                statement.setString(3, entry.type().name());
                statement.setString(4, entry.currency());
                statement.setBigDecimal(5, entry.amount());
                statement.setString(6, entry.itemData());
                statement.setBoolean(7, entry.claimed());
                statement.setLong(8, entry.createdAt().toEpochMilli());
                statement.setObject(9, entry.claimedAt() == null ? null : Timestamp.from(entry.claimedAt()));
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<List<MailboxEntry>> mailbox(UUID ownerUuid, boolean unclaimedOnly) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM mailbox_entries WHERE owner_uuid = ?" + (unclaimedOnly ? " AND claimed = false" : "") + " ORDER BY created_at DESC";
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, ownerUuid.toString());
                try (ResultSet result = statement.executeQuery()) {
                    List<MailboxEntry> entries = new ArrayList<>();
                    while (result.next()) {
                        entries.add(readMailbox(result));
                    }
                    return entries;
                }
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<List<MailboxEntry>> claimMailbox(UUID ownerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection()) {
                return TransactionExecutor.run(connection, transactional -> {
                    List<MailboxEntry> entries = new ArrayList<>();
                    try (PreparedStatement select = transactional.prepareStatement("SELECT * FROM mailbox_entries WHERE owner_uuid = ? AND claimed = false ORDER BY created_at ASC")) {
                        select.setString(1, ownerUuid.toString());
                        try (ResultSet result = select.executeQuery()) {
                            while (result.next()) {
                                entries.add(readMailbox(result));
                            }
                        }
                    }
                    try (PreparedStatement update = transactional.prepareStatement("UPDATE mailbox_entries SET claimed = true, claimed_at = ? WHERE owner_uuid = ? AND claimed = false")) {
                        update.setLong(1, System.currentTimeMillis());
                        update.setString(2, ownerUuid.toString());
                        update.executeUpdate();
                    }
                    return entries;
                });
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Boolean> placeBid(UUID listingId, UUID bidder, BigDecimal visibleAmount, BigDecimal maximumAmount) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection()) {
                return TransactionExecutor.run(connection, transactional -> {
                    AuctionListing listing = findListingForUpdate(transactional, listingId).orElse(null);
                    if (listing == null || listing.status() != AuctionStatus.ACTIVE || listing.type() != AuctionType.BIDDING || visibleAmount.compareTo(listing.highestBid()) <= 0) {
                        return false;
                    }
                    try (PreparedStatement bid = transactional.prepareStatement("INSERT INTO bids(id, listing_id, bidder_uuid, visible_amount, maximum_amount, created_at) VALUES (?, ?, ?, ?, ?, ?)")) {
                        bid.setString(1, UUID.randomUUID().toString());
                        bid.setString(2, listingId.toString());
                        bid.setString(3, bidder.toString());
                        bid.setBigDecimal(4, visibleAmount);
                        bid.setBigDecimal(5, maximumAmount);
                        bid.setLong(6, System.currentTimeMillis());
                        bid.executeUpdate();
                    }
                    try (PreparedStatement update = transactional.prepareStatement("UPDATE listings SET highest_bidder_uuid = ?, highest_bid = ?, proxy_max = ?, bid_count = bid_count + 1, version = version + 1 WHERE id = ? AND version = ?")) {
                        update.setString(1, bidder.toString());
                        update.setBigDecimal(2, visibleAmount);
                        update.setBigDecimal(3, maximumAmount);
                        update.setString(4, listingId.toString());
                        update.setLong(5, listing.version());
                        return update.executeUpdate() == 1;
                    }
                });
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> insertOffer(Offer offer) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO offers(id, listing_id, buyer_uuid, amount, message, status, created_at, expires_at)
                     VALUES (?, ?, ?, ?, ?, 'OPEN', ?, ?)
                     """)) {
                statement.setString(1, offer.id().toString());
                statement.setString(2, offer.listingId().toString());
                statement.setString(3, offer.buyerUuid().toString());
                statement.setBigDecimal(4, offer.amount());
                statement.setString(5, offer.message());
                statement.setLong(6, Instant.now().toEpochMilli());
                statement.setLong(7, offer.expiresAt().toEpochMilli());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> insertBuyOrder(BuyOrder order, int totalQuantity) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO buy_orders(id, buyer_uuid, material, quantity_total, quantity_remaining, unit_price, currency, fingerprint, status, created_at, expires_at)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE', ?, ?)
                     """)) {
                statement.setString(1, order.id().toString());
                statement.setString(2, order.buyerUuid().toString());
                statement.setString(3, order.material());
                statement.setInt(4, totalQuantity);
                statement.setInt(5, order.quantityRemaining());
                statement.setBigDecimal(6, order.unitPrice());
                statement.setString(7, order.currency());
                statement.setString(8, order.fingerprint());
                statement.setLong(9, Instant.now().toEpochMilli());
                statement.setLong(10, order.expiresAt().toEpochMilli());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Boolean> toggleWatch(UUID playerUuid, UUID listingId) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection()) {
                return TransactionExecutor.run(connection, transactional -> {
                    try (PreparedStatement find = transactional.prepareStatement("SELECT 1 FROM watchlist WHERE player_uuid = ? AND listing_id = ?")) {
                        find.setString(1, playerUuid.toString());
                        find.setString(2, listingId.toString());
                        try (ResultSet result = find.executeQuery()) {
                            if (result.next()) {
                                try (PreparedStatement delete = transactional.prepareStatement("DELETE FROM watchlist WHERE player_uuid = ? AND listing_id = ?")) {
                                    delete.setString(1, playerUuid.toString());
                                    delete.setString(2, listingId.toString());
                                    delete.executeUpdate();
                                }
                                return false;
                            }
                        }
                    }
                    try (PreparedStatement insert = transactional.prepareStatement("INSERT INTO watchlist(player_uuid, listing_id, created_at) VALUES (?, ?, ?)")) {
                        insert.setString(1, playerUuid.toString());
                        insert.setString(2, listingId.toString());
                        insert.setLong(3, System.currentTimeMillis());
                        insert.executeUpdate();
                    }
                    return true;
                });
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> recordSale(AuctionListing listing, UUID buyerUuid, BigDecimal amount, int quantity) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO market_sales(id, seller_uuid, buyer_uuid, material, fingerprint, amount, quantity, sold_at)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                     """)) {
                statement.setString(1, UUID.randomUUID().toString());
                statement.setString(2, listing.sellerUuid().toString());
                statement.setString(3, buyerUuid.toString());
                statement.setString(4, listing.material());
                statement.setString(5, listing.itemFingerprint());
                statement.setBigDecimal(6, amount);
                statement.setInt(7, quantity);
                statement.setLong(8, System.currentTimeMillis());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<BigDecimal> averageSalePrice(String material) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "all".equalsIgnoreCase(material)
                ? "SELECT COALESCE(AVG(amount / quantity), 0) FROM market_sales"
                : "SELECT COALESCE(AVG(amount / quantity), 0) FROM market_sales WHERE material = ?";
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                if (!"all".equalsIgnoreCase(material)) {
                    statement.setString(1, material.toUpperCase());
                }
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? result.getBigDecimal(1) : BigDecimal.ZERO;
                }
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> audit(String action, UUID actor, UUID target, UUID listingId, BigDecimal amount, String currency, String detailJson, String serverId) {
        return CompletableFuture.runAsync(() -> {
            try (Connection connection = database.connection();
                 PreparedStatement statement = connection.prepareStatement("INSERT INTO audit_log(id, actor_uuid, target_uuid, listing_id, transaction_id, action, amount, currency, detail_json, server_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                statement.setString(1, UUID.randomUUID().toString());
                statement.setString(2, actor == null ? null : actor.toString());
                statement.setString(3, target == null ? null : target.toString());
                statement.setString(4, listingId == null ? null : listingId.toString());
                statement.setString(5, null);
                statement.setString(6, action);
                statement.setBigDecimal(7, amount == null ? BigDecimal.ZERO : amount);
                statement.setString(8, currency == null ? "vault" : currency);
                statement.setString(9, detailJson == null ? "{}" : detailJson);
                statement.setString(10, serverId);
                statement.setLong(11, System.currentTimeMillis());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Long> count(String table) {
        if (!List.of("listings", "mailbox_entries", "audit_log", "buy_orders", "offers", "watchlist", "market_sales").contains(table)) {
            return CompletableFuture.completedFuture(0L);
        }
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = database.connection(); Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
                return result.next() ? result.getLong(1) : 0L;
            } catch (SQLException exception) {
                throw new RepositoryException(exception);
            }
        }, database.executor());
    }

    private Optional<AuctionListing> findListingForUpdate(Connection connection, UUID listingId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM listings WHERE id = ?")) {
            statement.setString(1, listingId.toString());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(readListing(result));
                }
                return Optional.empty();
            }
        }
    }

    private void bindListing(PreparedStatement statement, AuctionListing listing) throws SQLException {
        statement.setString(1, listing.id().toString());
        statement.setString(2, listing.sellerUuid().toString());
        statement.setString(3, listing.sellerName());
        statement.setString(4, listing.type().name());
        statement.setString(5, listing.status().name());
        statement.setString(6, listing.itemData());
        statement.setString(7, listing.itemFingerprint());
        statement.setString(8, listing.material());
        statement.setString(9, listing.category());
        statement.setString(10, listing.currency());
        statement.setBigDecimal(11, listing.unitPrice());
        statement.setInt(12, listing.quantityTotal());
        statement.setInt(13, listing.quantityRemaining());
        statement.setBoolean(14, listing.allowPartial());
        statement.setLong(15, listing.createdAt().toEpochMilli());
        statement.setLong(16, listing.expiresAt().toEpochMilli());
        statement.setLong(17, listing.version());
        statement.setString(18, listing.highestBidder() == null ? null : listing.highestBidder().toString());
        statement.setBigDecimal(19, listing.highestBid());
        statement.setBigDecimal(20, listing.proxyMax());
        statement.setInt(21, listing.bidCount());
        statement.setLong(22, listing.views());
    }

    private AuctionListing readListing(ResultSet result) throws SQLException {
        String highestBidder = result.getString("highest_bidder_uuid");
        return new AuctionListing(
            UUID.fromString(result.getString("id")),
            UUID.fromString(result.getString("seller_uuid")),
            result.getString("seller_name"),
            AuctionType.valueOf(result.getString("type")),
            AuctionStatus.valueOf(result.getString("status")),
            result.getString("item_data"),
            result.getString("item_fingerprint"),
            result.getString("material"),
            result.getString("category"),
            result.getString("currency"),
            result.getBigDecimal("unit_price"),
            result.getInt("quantity_total"),
            result.getInt("quantity_remaining"),
            result.getBoolean("allow_partial"),
            Instant.ofEpochMilli(result.getLong("created_at")),
            Instant.ofEpochMilli(result.getLong("expires_at")),
            result.getLong("version"),
            highestBidder == null ? null : UUID.fromString(highestBidder),
            result.getBigDecimal("highest_bid"),
            result.getBigDecimal("proxy_max"),
            result.getInt("bid_count"),
            result.getLong("views")
        );
    }

    private MailboxEntry readMailbox(ResultSet result) throws SQLException {
        long claimedAt = result.getLong("claimed_at");
        boolean claimedAtWasNull = result.wasNull();
        return new MailboxEntry(
            UUID.fromString(result.getString("id")),
            UUID.fromString(result.getString("owner_uuid")),
            MailboxEntryType.valueOf(result.getString("type")),
            result.getString("currency"),
            result.getBigDecimal("amount"),
            result.getString("item_data"),
            result.getBoolean("claimed"),
            Instant.ofEpochMilli(result.getLong("created_at")),
            claimedAtWasNull ? null : Instant.ofEpochMilli(claimedAt)
        );
    }

    public static final class RepositoryException extends RuntimeException {
        public RepositoryException(Throwable cause) {
            super(cause);
        }
    }
}
