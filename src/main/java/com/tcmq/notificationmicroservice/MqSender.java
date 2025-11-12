package com.tcmq.notificationmicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class MqSender {

    private final JmsTemplate jms;
    private final ObjectMapper mapper = new ObjectMapper();
    @Value("${app.queue.final-results:final_results}")
    private String final_results;

    public MqSender(JmsTemplate jms) {
        this.jms = jms;
    }

    public void send(TradeMessage msg) {
        try {
            String json = mapper.writeValueAsString(msg);
            jms.convertAndSend(final_results, json);
            System.out.println("Published final decision → " + json);
        } catch (Exception e) {
            throw new RuntimeException("JSON conversion failed", e);
        }
    }
}
