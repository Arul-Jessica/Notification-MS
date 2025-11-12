package com.tcmq.notificationmicroservice;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class NotificationRecord {
    @Id
    @GeneratedValue
    public Long id;

    public String tradeId;
    public String ruleDecision;
    public String fraudDecision;
    public String finalDecision;
    public String lastSource;
    public Instant updatedAt;
}
