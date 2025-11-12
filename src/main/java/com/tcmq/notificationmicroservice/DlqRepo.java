package com.tcmq.notificationmicroservice;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DlqRepo extends JpaRepository<DlqRecord, Long> { }
