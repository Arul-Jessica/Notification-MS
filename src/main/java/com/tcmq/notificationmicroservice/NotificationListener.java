package com.tcmq.notificationmicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.Optional;

@Component
public class NotificationListener {

    private final NotificationRepo repo;
    private final MqSender mqSender;
    private final ObjectMapper mapper = new ObjectMapper();

    public NotificationListener(NotificationRepo repo, MqSender mqSender) {
        this.repo = repo;
        this.mqSender = mqSender;
    }

    @JmsListener(destination = "rule_results")
    public void handleRule(String json) throws Exception {
        TradeMessage msg = mapper.readValue(json, TradeMessage.class);
        upsertDecision(msg.tradeId, "RULE", msg.decision);
    }

    @JmsListener(destination = "fraud_results")
    public void handleFraud(String json) throws Exception {
        TradeMessage msg = mapper.readValue(json, TradeMessage.class);
        upsertDecision(msg.tradeId, "FRAUD", msg.decision);
    }

    private synchronized void upsertDecision(String tradeId, String source, String decision) throws Exception {
        Optional<NotificationRecord> optional = repo.findByTradeId(tradeId);
        NotificationRecord rec = optional.orElseGet(NotificationRecord::new);
        rec.tradeId = tradeId;

        if ("RULE".equals(source)) {
            rec.ruleDecision = decision;
        } else if ("FRAUD".equals(source)) {
            rec.fraudDecision = decision;
        }

        rec.lastSource = source;
        rec.updatedAt = Instant.now();
        repo.save(rec);

        System.out.println("Stored state for trade " + tradeId + " (" + source + " → " + decision + ")");

        if (rec.ruleDecision != null && rec.fraudDecision != null) {
            rec.finalDecision =
                    (rec.ruleDecision.equals("PASS") && rec.fraudDecision.equals("PASS"))
                            ? "APPROVED"
                            : "REJECTED";
            repo.save(rec);

            TradeMessage finalMsg = new TradeMessage();
            finalMsg.tradeId = rec.tradeId;
            finalMsg.decision = rec.finalDecision;
            finalMsg.source = "NOTIFICATION";
            finalMsg.timestamp = Instant.now().toString();

            mqSender.send(finalMsg);

            System.out.println("Published final decision → " + rec.tradeId + " = " + rec.finalDecision);
        }
    }
}
