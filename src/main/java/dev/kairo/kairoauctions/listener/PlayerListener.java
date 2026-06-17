package dev.kairo.kairoauctions.listener;

import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerListener implements Listener {
    private final MailboxService mailboxService;
    private final SchedulerAdapter scheduler;

    public PlayerListener(MailboxService mailboxService, SchedulerAdapter scheduler) {
        this.mailboxService = mailboxService;
        this.scheduler = scheduler;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        mailboxService.mailbox(event.getPlayer().getUniqueId()).thenAccept(entries -> {
            if (!entries.isEmpty()) {
                scheduler.runSync(() -> event.getPlayer().sendMessage("You have " + entries.size() + " KairoAuctions mailbox entries. Use /ah mailbox."));
            }
        });
    }
}
