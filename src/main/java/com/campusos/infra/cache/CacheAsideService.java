package com.campusos.infra.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
public class CacheAsideService {
    private final StringRedisTemplate redis;
    private final Map<String, LocalValue> localCache = new ConcurrentHashMap<>();

    public CacheAsideService(StringRedisTemplate redis) { this.redis = redis; }

    public String getOrLoad(String key, Supplier<String> loader, Duration ttl) {
        try {
            String cached = redis.opsForValue().get(key);
            if (cached != null) return cached;
            String value = loader.get();
            if (value != null) redis.opsForValue().set(key, value, ttl);
            return value;
        } catch (RuntimeException unavailable) {
            LocalValue local = localCache.get(key);
            if (local != null && local.expiresAt.isAfter(Instant.now())) return local.value;
            String value = loader.get();
            if (value != null) localCache.put(key, new LocalValue(value, Instant.now().plus(ttl)));
            return value;
        }
    }

    public void evict(String key) {
        localCache.remove(key);
        try { redis.delete(key); } catch (RuntimeException ignored) { }
    }

    public long increment(String key, Duration ttl) {
        return increment(key, 1, ttl);
    }

    public long increment(String key, long delta, Duration ttl) {
        try {
            Long value = redis.opsForValue().increment(key, delta);
            if (value != null && value == delta) redis.expire(key, ttl);
            return value == null ? 0 : value;
        } catch (RuntimeException unavailable) {
            LocalValue local = localCache.compute(key, (ignored, previous) -> {
                if (previous == null || previous.expiresAt.isBefore(Instant.now())) return new LocalValue(Long.toString(delta), Instant.now().plus(ttl));
                return new LocalValue(Long.toString(Long.parseLong(previous.value) + delta), previous.expiresAt);
            });
            return Long.parseLong(local.value);
        }
    }

    private record LocalValue(String value, Instant expiresAt) { }
}
