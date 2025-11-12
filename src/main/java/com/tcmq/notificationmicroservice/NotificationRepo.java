package com.tcmq.notificationmicroservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NotificationRepo extends JpaRepository<NotificationRecord, Long> {
    Optional<NotificationRecord> findByTradeId(String tradeId);
}
