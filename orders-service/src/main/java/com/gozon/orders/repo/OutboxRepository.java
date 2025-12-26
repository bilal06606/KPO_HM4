package com.gozon.orders.repo;

import com.gozon.orders.domain.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxMessage, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "select * from outbox where status = 'PENDING' order by created_at asc limit 1 for update skip locked", nativeQuery = true)
    Optional<OutboxMessage> lockNextPending();

    boolean existsByAggregateIdAndType(UUID aggregateId, String type);
}
