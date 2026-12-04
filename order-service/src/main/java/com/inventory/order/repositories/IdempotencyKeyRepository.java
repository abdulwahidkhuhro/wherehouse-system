package com.inventory.order.repositories;

import java.time.Instant;
import java.util.Optional;

import com.inventory.order.entities.IdempotencyKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, String> {

    Optional<IdempotencyKey> findByIdempotencyKeyAndExpiresAtAfter(String idempotencyKey, Instant now);

    @Modifying
    @Query("DELETE FROM IdempotencyKey k WHERE k.expiresAt <= :cutoff")
    int deleteExpiredKeys(@Param("cutoff") Instant cutoff);
}