package com.research.management.common;

import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class TokenStore {

    private final ConcurrentHashMap<String, Object> store = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> expiresAt = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "token-store-cleanup");
        t.setDaemon(true);
        return t;
    });

    public TokenStore() {
        scheduler.scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.MINUTES);
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        store.put(key, value);
        expiresAt.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
    }

    public Object get(String key) {
        checkExpired(key);
        return store.get(key);
    }

    public void delete(String key) {
        store.remove(key);
        expiresAt.remove(key);
    }

    public long increment(String key, long delta) {
        Object result = store.merge(key, delta, (old, d) -> {
            long oldVal = (old instanceof Long) ? (Long) old : Long.parseLong(old.toString());
            long deltaVal = (d instanceof Long) ? (Long) d : Long.parseLong(d.toString());
            return oldVal + deltaVal;
        });
        return (result instanceof Long) ? (Long) result : Long.parseLong(result.toString());
    }

    public void expire(String key, long timeout, TimeUnit unit) {
        if (store.containsKey(key)) {
            expiresAt.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
        }
    }

    private void checkExpired(String key) {
        Long expire = expiresAt.get(key);
        if (expire != null && System.currentTimeMillis() > expire) {
            store.remove(key);
            expiresAt.remove(key);
        }
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        expiresAt.entrySet().removeIf(entry -> {
            if (now > entry.getValue()) {
                store.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }

    @PreDestroy
    public void destroy() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
