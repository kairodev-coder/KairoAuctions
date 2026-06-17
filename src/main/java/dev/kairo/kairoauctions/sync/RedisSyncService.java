package dev.kairo.kairoauctions.sync;

import dev.kairo.kairoauctions.config.DatabaseConfig;
import java.util.logging.Logger;
import redis.clients.jedis.JedisPooled;

public final class RedisSyncService implements SyncService {
    private final DatabaseConfig config;
    private final Logger logger;
    private JedisPooled jedis;

    public RedisSyncService(DatabaseConfig config, Logger logger) {
        this.config = config;
        this.logger = logger;
    }

    @Override
    public void start() {
        try {
            this.jedis = config.redisPassword().isBlank()
                ? new JedisPooled(config.redisHost(), config.redisPort())
                : new JedisPooled(config.redisHost(), config.redisPort(), null, config.redisPassword());
            logger.info("Redis synchronization enabled.");
        } catch (RuntimeException exception) {
            logger.warning("Redis synchronization is disabled because the connection failed.");
            this.jedis = null;
        }
    }

    @Override
    public void stop() {
        if (jedis != null) {
            jedis.close();
        }
    }

    @Override
    public void publish(SyncMessage message) {
        if (jedis != null) {
            jedis.publish(config.redisChannel(), message.type() + ":" + message.id());
        }
    }
}
