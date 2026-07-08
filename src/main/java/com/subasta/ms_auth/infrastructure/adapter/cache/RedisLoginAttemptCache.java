package com.subasta.ms_auth.infrastructure.adapter.cache;

import com.subasta.ms_auth.application.port.out.cache.ILoginAttemptCache;
import com.subasta.ms_auth.infrastructure.config.AuthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class RedisLoginAttemptCache implements ILoginAttemptCache {

    private static final String KEY_PREFIX = "login:attempts:";

    private final ReactiveStringRedisTemplate redis;
    private final AuthProperties authProperties;

    @Override
    public Mono<Integer> getAttempts(String email) {
        String key = buildKey(email);
        return redis.opsForValue().get(key)
                .map(Integer::parseInt)
                .defaultIfEmpty(0);
    }

    @Override
    public Mono<Integer> incrementAttempts(String email) {
        String key = buildKey(email);
        return redis.opsForValue().increment(key)
                .flatMap(count -> redis.expire(key, authProperties.getBlockDuration()).thenReturn(count.intValue()));
    }

    @Override
    public Mono<Void> resetAttempts(String email) {
        String key = buildKey(email);
        return redis.delete(key).then();
    }

    @Override
    public Mono<Boolean> isBlocked(String email) {
        return getAttempts(email)
                .map(attempts -> attempts > authProperties.getMaxAttempts());
    }

    private String buildKey(String email) {
        return KEY_PREFIX + email.toLowerCase();
    }
}
