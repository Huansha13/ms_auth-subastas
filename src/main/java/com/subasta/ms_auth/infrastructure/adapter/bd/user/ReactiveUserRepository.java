package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ReactiveUserRepository extends ReactiveCrudRepository<UserEntity, Long> {
}