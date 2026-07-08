package com.subasta.ms_auth.infrastructure.adapter.cache;

import com.subasta.ms_auth.application.port.out.bd.ILoginAttemptRepository;
import com.subasta.ms_auth.application.port.out.cache.ILoginAttemptCache;
import com.subasta.ms_auth.infrastructure.config.AuthProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class PersistentLoginAttemptCache implements ILoginAttemptCache {

    private static final String KEY_PREFIX = "login:attempts:";

    private final RedisLoginAttemptCache redisCache;
    private final ReactiveStringRedisTemplate redis;
    private final ILoginAttemptRepository dbRepository;
    private final AuthProperties authProperties;

    @Override
    public Mono<Integer> getAttempts(String email) {
        String key = buildKey(email);
        return redis.opsForValue().get(key)
                .map(Integer::parseInt)
                .switchIfEmpty(Mono.defer(() ->
                        dbRepository.findAttemptsByEmail(email)
                                .flatMap(dbAttempts -> {
                                    if (dbAttempts > 0) {
                                        return redis.opsForValue()
                                                .set(key, String.valueOf(dbAttempts),
                                                        authProperties.getBlockDuration())
                                                .thenReturn(dbAttempts);
                                    }
                                    return Mono.just(0);
                                })
                ));
    }

    @Override
    public Mono<Void> incrementAttempts(String email) {
        return redisCache.incrementAttempts(email)
                .then(dbRepository.upsertIncrement(email))
                .doOnSuccess(v -> log.debug("[ATTEMPTS] Incrementado para email: {}", email));
    }

    @Override
    public Mono<Void> resetAttempts(String email) {
        return redisCache.resetAttempts(email)
                .then(dbRepository.deleteByEmail(email))
                .doOnSuccess(v -> log.debug("[ATTEMPTS] Reset para email: {}", email));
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
