package com.campusos.infra.counter;

import com.campusos.infra.cache.CacheAsideService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CounterService {
    private final CacheAsideService cache;
    private final JdbcTemplate jdbcTemplate;

    public CounterService(CacheAsideService cache, JdbcTemplate jdbcTemplate) { this.cache = cache; this.jdbcTemplate = jdbcTemplate; }

    public long increment(Long ownerId, String name, long delta) {
        return cache.increment("campusos:counter:" + ownerId + ":" + name, delta, java.time.Duration.ofDays(1));
    }

    @Transactional
    public int recordBatch(Long ownerId, List<CounterDelta> deltas) {
        LocalDateTime now = LocalDateTime.now();
        List<Object[]> args = deltas.stream().map(delta -> new Object[]{ownerId, delta.name(), delta.delta(), now}).toList();
        jdbcTemplate.batchUpdate("INSERT INTO counter_events (id, owner_id, counter_name, delta_value, created_at) VALUES (?, ?, ?, ?, ?)",
                args, args.size(), (statement, values) -> {
                    statement.setLong(1, com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
                    statement.setLong(2, (Long) values[0]); statement.setString(3, (String) values[1]);
                    statement.setLong(4, (Long) values[2]); statement.setObject(5, values[3]);
                });
        return deltas.size();
    }

    public record CounterDelta(String name, long delta) { }
}
