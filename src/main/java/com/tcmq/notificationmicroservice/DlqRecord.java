package com.tcmq.notificationmicroservice;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class DlqRecord {
    @Id
    @GeneratedValue
    public Long id;
    public String payload;
    public String reason;
    public Instant createdAt;
}
