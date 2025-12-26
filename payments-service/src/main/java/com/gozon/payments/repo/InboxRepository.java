package com.gozon.payments.repo;

import com.gozon.payments.domain.InboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface InboxRepository extends JpaRepository<InboxMessage, UUID> {
}
