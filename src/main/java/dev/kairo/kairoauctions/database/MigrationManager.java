package dev.kairo.kairoauctions.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class MigrationManager {
    private final DatabaseManager database;
    private final DatabaseType type;

    public MigrationManager(DatabaseManager database, DatabaseType type) {
        this.database = database;
        this.type = type;
    }

    public void migrate() {
        try (Connection connection = database.connection(); Statement statement = connection.createStatement()) {
            if (type == DatabaseType.SQLITE) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            statement.execute("CREATE TABLE IF NOT EXISTS schema_version (version INTEGER PRIMARY KEY, applied_at BIGINT NOT NULL)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS listings (
                    id VARCHAR(36) PRIMARY KEY,
                    seller_uuid VARCHAR(36) NOT NULL,
                    seller_name VARCHAR(64) NOT NULL,
                    type VARCHAR(32) NOT NULL,
                    status VARCHAR(32) NOT NULL,
                    item_data TEXT NOT NULL,
                    item_fingerprint VARCHAR(256) NOT NULL,
                    material VARCHAR(64) NOT NULL,
                    category VARCHAR(64) NOT NULL,
                    currency VARCHAR(32) NOT NULL,
                    unit_price DECIMAL(19,4) NOT NULL,
                    quantity_total INTEGER NOT NULL,
                    quantity_remaining INTEGER NOT NULL,
                    allow_partial BOOLEAN NOT NULL,
                    created_at BIGINT NOT NULL,
                    expires_at BIGINT NOT NULL,
                    version BIGINT NOT NULL,
                    highest_bidder_uuid VARCHAR(36),
                    highest_bid DECIMAL(19,4) NOT NULL DEFAULT 0,
                    proxy_max DECIMAL(19,4) NOT NULL DEFAULT 0,
                    bid_count INTEGER NOT NULL DEFAULT 0,
                    views BIGINT NOT NULL DEFAULT 0
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_status ON listings(status)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_seller ON listings(seller_uuid)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_category ON listings(category)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_expires ON listings(expires_at)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_price ON listings(unit_price)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_listings_fingerprint ON listings(item_fingerprint)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS bids (
                    id VARCHAR(36) PRIMARY KEY,
                    listing_id VARCHAR(36) NOT NULL,
                    bidder_uuid VARCHAR(36) NOT NULL,
                    visible_amount DECIMAL(19,4) NOT NULL,
                    maximum_amount DECIMAL(19,4) NOT NULL,
                    created_at BIGINT NOT NULL
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_bids_listing ON bids(listing_id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_bids_bidder ON bids(bidder_uuid)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS offers (
                    id VARCHAR(36) PRIMARY KEY,
                    listing_id VARCHAR(36) NOT NULL,
                    buyer_uuid VARCHAR(36) NOT NULL,
                    amount DECIMAL(19,4) NOT NULL,
                    message TEXT NOT NULL,
                    status VARCHAR(32) NOT NULL,
                    created_at BIGINT NOT NULL,
                    expires_at BIGINT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS buy_orders (
                    id VARCHAR(36) PRIMARY KEY,
                    buyer_uuid VARCHAR(36) NOT NULL,
                    material VARCHAR(64) NOT NULL,
                    quantity_total INTEGER NOT NULL,
                    quantity_remaining INTEGER NOT NULL,
                    unit_price DECIMAL(19,4) NOT NULL,
                    currency VARCHAR(32) NOT NULL,
                    fingerprint VARCHAR(256) NOT NULL,
                    status VARCHAR(32) NOT NULL,
                    created_at BIGINT NOT NULL,
                    expires_at BIGINT NOT NULL
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_buy_orders_fingerprint ON buy_orders(fingerprint, status)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id VARCHAR(36) PRIMARY KEY,
                    listing_id VARCHAR(36),
                    buyer_uuid VARCHAR(36),
                    seller_uuid VARCHAR(36),
                    currency VARCHAR(32) NOT NULL,
                    gross DECIMAL(19,4) NOT NULL,
                    fee DECIMAL(19,4) NOT NULL,
                    tax DECIMAL(19,4) NOT NULL,
                    seller_net DECIMAL(19,4) NOT NULL,
                    item_data TEXT,
                    state VARCHAR(32) NOT NULL,
                    failure_reason TEXT,
                    retry_count INTEGER NOT NULL DEFAULT 0,
                    server_id VARCHAR(64) NOT NULL,
                    created_at BIGINT NOT NULL,
                    completed_at BIGINT
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_transactions_state ON transactions(state)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS transaction_steps (
                    id VARCHAR(36) PRIMARY KEY,
                    transaction_id VARCHAR(36) NOT NULL,
                    action VARCHAR(64) NOT NULL,
                    amount DECIMAL(19,4) NOT NULL,
                    currency VARCHAR(32) NOT NULL,
                    created_at BIGINT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS mailbox_entries (
                    id VARCHAR(36) PRIMARY KEY,
                    owner_uuid VARCHAR(36) NOT NULL,
                    type VARCHAR(32) NOT NULL,
                    currency VARCHAR(32) NOT NULL,
                    amount DECIMAL(19,4) NOT NULL,
                    item_data TEXT,
                    claimed BOOLEAN NOT NULL,
                    created_at BIGINT NOT NULL,
                    claimed_at BIGINT
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_mailbox_owner_claimed ON mailbox_entries(owner_uuid, claimed)");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS watchlist (
                    player_uuid VARCHAR(36) NOT NULL,
                    listing_id VARCHAR(36) NOT NULL,
                    created_at BIGINT NOT NULL,
                    PRIMARY KEY(player_uuid, listing_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS market_sales (
                    id VARCHAR(36) PRIMARY KEY,
                    seller_uuid VARCHAR(36) NOT NULL,
                    buyer_uuid VARCHAR(36) NOT NULL,
                    material VARCHAR(64) NOT NULL,
                    fingerprint VARCHAR(256) NOT NULL,
                    amount DECIMAL(19,4) NOT NULL,
                    quantity INTEGER NOT NULL,
                    sold_at BIGINT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS seller_ratings (
                    id VARCHAR(36) PRIMARY KEY,
                    seller_uuid VARCHAR(36) NOT NULL,
                    buyer_uuid VARCHAR(36) NOT NULL,
                    rating INTEGER NOT NULL,
                    comment TEXT NOT NULL,
                    created_at BIGINT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS audit_log (
                    id VARCHAR(36) PRIMARY KEY,
                    actor_uuid VARCHAR(36),
                    target_uuid VARCHAR(36),
                    listing_id VARCHAR(36),
                    transaction_id VARCHAR(36),
                    action VARCHAR(64) NOT NULL,
                    amount DECIMAL(19,4) NOT NULL DEFAULT 0,
                    currency VARCHAR(32) NOT NULL DEFAULT 'vault',
                    detail_json TEXT NOT NULL,
                    server_id VARCHAR(64) NOT NULL,
                    created_at BIGINT NOT NULL
                )
                """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_audit_actor_time ON audit_log(actor_uuid, created_at)");
            statement.execute("INSERT " + ignoreSyntax() + " INTO schema_version(version, applied_at) VALUES (1, " + System.currentTimeMillis() + ")");
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not migrate KairoAuctions database", exception);
        }
    }

    private String ignoreSyntax() {
        return type == DatabaseType.MYSQL ? "IGNORE" : "OR IGNORE";
    }
}
