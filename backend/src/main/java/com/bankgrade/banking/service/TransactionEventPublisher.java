package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.LedgerTransaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionEventPublisher {
    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public TransactionEventPublisher(KafkaTemplate<String, String> kafka,
            @Value("${app.kafka.transaction-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(LedgerTransaction transaction) {
        String payload = """
                {"transactionId":"%s","sourceAccount":"%s","destinationAccount":"%s","amount":"%s","status":"%s"}
                """.formatted(
                transaction.getId(),
                transaction.getSourceAccount().getAccountNumber(),
                transaction.getDestinationAccount().getAccountNumber(),
                transaction.getAmount(),
                transaction.getStatus());
        kafka.send(topic, transaction.getId().toString(), payload);
    }
}
