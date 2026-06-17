package dev.kairo.kairoauctions.config;

import dev.kairo.kairoauctions.util.DurationParser;
import java.math.BigDecimal;
import java.time.Duration;
import org.bukkit.configuration.file.FileConfiguration;

public final class MainConfig {
    private final FileConfiguration config;

    public MainConfig(FileConfiguration config) {
        this.config = config;
    }

    public String serverId() {
        return config.getString("general.server-id", "default");
    }

    public String defaultCurrency() {
        return config.getString("general.default-currency", "vault");
    }

    public boolean debug() {
        return config.getBoolean("general.debug", false);
    }

    public int defaultListingLimit() {
        return config.getInt("limits.default-listing-limit", 30);
    }

    public BigDecimal minPrice() {
        return decimal("limits.min-price", "0.01");
    }

    public BigDecimal maxPrice() {
        return decimal("limits.max-price", "1000000000.00");
    }

    public int maxDecimalPlaces() {
        return config.getInt("limits.max-decimal-places", 2);
    }

    public int maxSerializedBytes() {
        return config.getInt("limits.max-item-serialized-bytes", 262144);
    }

    public Duration defaultListingDuration() {
        return duration("durations.default-listing", Duration.ofDays(7));
    }

    public Duration minListingDuration() {
        return duration("durations.minimum-listing", Duration.ofMinutes(5));
    }

    public Duration maxListingDuration() {
        return duration("durations.maximum-listing", Duration.ofDays(30));
    }

    public BigDecimal listingFlatFee() {
        return decimal("fees.listing-flat", "0");
    }

    public BigDecimal listingPercentFee() {
        return decimal("fees.listing-percent", "0");
    }

    public BigDecimal salePercentFee() {
        return decimal("fees.sale-percent", "2.5");
    }

    public BigDecimal salePercentTax() {
        return decimal("taxes.sale-percent", "0");
    }

    public boolean partialPurchaseEnabled() {
        return config.getBoolean("partial-purchase.enabled", true);
    }

    public int partialMinQuantity() {
        return config.getInt("partial-purchase.min-quantity", 1);
    }

    public int partialQuantityStep() {
        return config.getInt("partial-purchase.quantity-step", 1);
    }

    public BigDecimal minFixedBidIncrement() {
        return decimal("bidding.min-fixed-increment", "1.0");
    }

    public BigDecimal minPercentBidIncrement() {
        return decimal("bidding.min-percent-increment", "0");
    }

    public boolean proxyBiddingEnabled() {
        return config.getBoolean("proxy-bidding.enabled", true);
    }

    public boolean antiSnipingEnabled() {
        return config.getBoolean("anti-sniping.enabled", true);
    }

    public Duration antiSnipingTrigger() {
        return duration("anti-sniping.trigger-before-end", Duration.ofMinutes(2));
    }

    public Duration antiSnipingExtension() {
        return duration("anti-sniping.extension", Duration.ofMinutes(2));
    }

    public int antiSnipingMaxExtensions() {
        return config.getInt("anti-sniping.max-extensions", 5);
    }

    public boolean preventOwnPurchase() {
        return config.getBoolean("moderation.prevent-own-purchase", true);
    }

    public boolean preventOwnBid() {
        return config.getBoolean("moderation.prevent-own-bid", true);
    }

    public Duration mailboxRetentionAfterClaim() {
        return duration("mailbox.retention-after-claim", Duration.ofDays(30));
    }

    public boolean mailboxNotifyOnJoin() {
        return config.getBoolean("mailbox.notify-on-join", true);
    }

    public int guiRefreshTicks() {
        return config.getInt("performance.gui-refresh-ticks", 40);
    }

    private Duration duration(String path, Duration fallback) {
        try {
            return DurationParser.parse(config.getString(path, ""));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    private BigDecimal decimal(String path, String fallback) {
        return new BigDecimal(config.getString(path, fallback));
    }
}
