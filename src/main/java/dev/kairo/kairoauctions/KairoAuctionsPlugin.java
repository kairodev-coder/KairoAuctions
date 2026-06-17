package dev.kairo.kairoauctions;

import dev.kairo.kairoauctions.api.KairoAuctionsApi;
import dev.kairo.kairoauctions.command.AuctionAdminCommand;
import dev.kairo.kairoauctions.command.AuctionCommand;
import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.DatabaseManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.economy.MoneyFormatter;
import dev.kairo.kairoauctions.gui.GuiManager;
import dev.kairo.kairoauctions.hook.VaultHook;
import dev.kairo.kairoauctions.listener.InventoryListener;
import dev.kairo.kairoauctions.listener.PlayerListener;
import dev.kairo.kairoauctions.service.AuditService;
import dev.kairo.kairoauctions.service.BidService;
import dev.kairo.kairoauctions.service.BuyOrderService;
import dev.kairo.kairoauctions.service.ListingService;
import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.service.MarketHistoryService;
import dev.kairo.kairoauctions.service.OfferService;
import dev.kairo.kairoauctions.service.PurchaseService;
import dev.kairo.kairoauctions.service.RecoveryService;
import dev.kairo.kairoauctions.service.SellerProfileService;
import dev.kairo.kairoauctions.service.WatchlistService;
import dev.kairo.kairoauctions.storage.ItemFingerprintService;
import dev.kairo.kairoauctions.storage.ItemSerializer;
import dev.kairo.kairoauctions.sync.LocalSyncService;
import dev.kairo.kairoauctions.sync.RedisSyncService;
import dev.kairo.kairoauctions.sync.SyncService;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class KairoAuctionsPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private SchedulerAdapter scheduler;
    private DatabaseManager databaseManager;
    private AuctionRepository auctionRepository;
    private CurrencyRegistry currencyRegistry;
    private ListingService listingService;
    private PurchaseService purchaseService;
    private BidService bidService;
    private MailboxService mailboxService;
    private GuiManager guiManager;
    private KairoAuctionsApi api;
    private SyncService syncService;

    @Override
    public void onEnable() {
        saveBundledResources();
        this.configManager = new ConfigManager(this);
        this.configManager.loadAll();
        this.scheduler = new SchedulerAdapter(this);

        this.databaseManager = new DatabaseManager(this, configManager.databaseConfig());
        this.databaseManager.start();
        this.databaseManager.migrate().join();
        this.auctionRepository = new AuctionRepository(databaseManager);

        VaultHook vaultHook = new VaultHook(this);
        this.currencyRegistry = new CurrencyRegistry(vaultHook, new MoneyFormatter(configManager.currencyConfig()));

        ItemSerializer itemSerializer = new ItemSerializer(configManager.mainConfig());
        ItemFingerprintService fingerprintService = new ItemFingerprintService();
        AuditService auditService = new AuditService(auctionRepository);
        this.mailboxService = new MailboxService(auctionRepository, itemSerializer, scheduler);
        this.listingService = new ListingService(configManager, auctionRepository, itemSerializer, fingerprintService, currencyRegistry, mailboxService, auditService, scheduler);
        this.purchaseService = new PurchaseService(configManager, auctionRepository, currencyRegistry, mailboxService, auditService, scheduler);
        this.bidService = new BidService(configManager, auctionRepository, currencyRegistry, mailboxService, auditService, scheduler);
        OfferService offerService = new OfferService(configManager, auctionRepository, currencyRegistry, mailboxService, auditService, scheduler);
        BuyOrderService buyOrderService = new BuyOrderService(configManager, auctionRepository, currencyRegistry, mailboxService, auditService, scheduler, fingerprintService, itemSerializer);
        WatchlistService watchlistService = new WatchlistService(auctionRepository);
        MarketHistoryService marketHistoryService = new MarketHistoryService(auctionRepository);
        SellerProfileService sellerProfileService = new SellerProfileService(auctionRepository);
        RecoveryService recoveryService = new RecoveryService(auctionRepository, mailboxService, auditService);

        this.syncService = createSyncService();
        this.syncService.start();
        this.guiManager = new GuiManager(this, configManager, listingService, purchaseService, mailboxService, buyOrderService, watchlistService, currencyRegistry);
        this.api = new KairoAuctionsApi(listingService, purchaseService, bidService, buyOrderService, mailboxService, marketHistoryService, sellerProfileService, currencyRegistry);

        registerCommands(offerService, buyOrderService, watchlistService, marketHistoryService, recoveryService);
        getServer().getPluginManager().registerEvents(new InventoryListener(guiManager), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(mailboxService, scheduler), this);
        CompletableFuture.runAsync(recoveryService::recover, databaseManager.executor());
        getLogger().info("KairoAuctions enabled.");
    }

    @Override
    public void onDisable() {
        if (syncService != null) {
            syncService.stop();
        }
        if (databaseManager != null) {
            databaseManager.close();
        }
        if (scheduler != null) {
            scheduler.close();
        }
    }

    public KairoAuctionsApi api() {
        return api;
    }

    public GuiManager guiManager() {
        return guiManager;
    }

    public ConfigManager configManager() {
        return configManager;
    }

    private void registerCommands(OfferService offerService, BuyOrderService buyOrderService, WatchlistService watchlistService, MarketHistoryService marketHistoryService, RecoveryService recoveryService) {
        AuctionCommand auctionCommand = new AuctionCommand(configManager, listingService, purchaseService, bidService, offerService, buyOrderService, mailboxService, watchlistService, marketHistoryService, guiManager, currencyRegistry);
        PluginCommand main = Objects.requireNonNull(getCommand("auctionhouse"));
        main.setExecutor(auctionCommand);
        main.setTabCompleter(auctionCommand);

        AuctionAdminCommand adminCommand = new AuctionAdminCommand(configManager, auctionRepository, listingService, mailboxService, recoveryService, currencyRegistry);
        PluginCommand admin = Objects.requireNonNull(getCommand("kairoauctions"));
        admin.setExecutor(adminCommand);
        admin.setTabCompleter(adminCommand);
    }

    private SyncService createSyncService() {
        if (configManager.databaseConfig().redisEnabled()) {
            return new RedisSyncService(configManager.databaseConfig(), getLogger());
        }
        return new LocalSyncService();
    }

    private void saveBundledResources() {
        String[] resources = {
            "config.yml", "messages.yml", "guis.yml", "categories.yml", "currencies.yml", "rules.yml", "database.yml"
        };
        for (String resource : resources) {
            saveResource(resource, false);
        }
    }
}
