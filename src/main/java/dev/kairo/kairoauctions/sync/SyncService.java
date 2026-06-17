package dev.kairo.kairoauctions.sync;

public interface SyncService {
    void start();

    void stop();

    void publish(SyncMessage message);
}
