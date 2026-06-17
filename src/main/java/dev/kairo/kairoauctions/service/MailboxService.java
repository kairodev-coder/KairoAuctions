package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.model.MailboxEntry;
import dev.kairo.kairoauctions.model.MailboxEntryType;
import dev.kairo.kairoauctions.storage.ItemSerializer;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class MailboxService {
    private final AuctionRepository repository;
    private final ItemSerializer serializer;
    private final SchedulerAdapter scheduler;

    public MailboxService(AuctionRepository repository, ItemSerializer serializer, SchedulerAdapter scheduler) {
        this.repository = repository;
        this.serializer = serializer;
        this.scheduler = scheduler;
    }

    public void addItem(UUID owner, MailboxEntryType type, String itemData, String currency) {
        repository.addMailbox(new MailboxEntry(UUID.randomUUID(), owner, type, currency, BigDecimal.ZERO, itemData, false, Instant.now(), null));
    }

    public void addMoney(UUID owner, MailboxEntryType type, String currency, BigDecimal amount) {
        repository.addMailbox(new MailboxEntry(UUID.randomUUID(), owner, type, currency, amount, null, false, Instant.now(), null));
    }

    public CompletableFuture<List<MailboxEntry>> mailbox(UUID owner) {
        return repository.mailbox(owner, true);
    }

    public CompletableFuture<Integer> claimAll(Player player, dev.kairo.kairoauctions.economy.CurrencyRegistry currencyRegistry) {
        return repository.claimMailbox(player.getUniqueId()).thenApply(entries -> {
            scheduler.runSync(() -> {
                for (MailboxEntry entry : entries) {
                    if (entry.itemData() != null && !entry.itemData().isBlank()) {
                        giveItemOrMailbox(player, entry.type(), entry.itemData(), entry.currency());
                    }
                    if (entry.amount().signum() > 0) {
                        currencyRegistry.deposit(player, entry.currency(), entry.amount());
                    }
                }
            });
            return entries.size();
        });
    }

    public void giveItemOrMailbox(Player player, MailboxEntryType type, String itemData, String currency) {
        ItemStack item = serializer.deserialize(itemData);
        if (player.getInventory().firstEmpty() == -1) {
            addItem(player.getUniqueId(), type, itemData, currency);
            return;
        }
        player.getInventory().addItem(item).values().forEach(leftover -> {
            String data = serializer.serialize(leftover);
            addItem(player.getUniqueId(), type, data, currency);
        });
    }
}
