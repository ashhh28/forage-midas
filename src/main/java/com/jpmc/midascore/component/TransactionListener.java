package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class TransactionListener {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DatabaseConduit databaseConduit;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String INCENTIVE_URL = "http://localhost:8080/incentive";

    @KafkaListener(topics = "${general.kafka-topic}")
    public void listen(Transaction transaction) {

        if (transaction == null) return;

        // 1. Call incentive API safely
        Incentive incentive;
        try {
            incentive = restTemplate.postForObject(
                    INCENTIVE_URL,
                    transaction,
                    Incentive.class
            );
        } catch (Exception e) {
            incentive = null;
        }

        double incentiveAmount = (incentive != null) ? incentive.getAmount() : 0.0;

        transaction.setIncentive(incentiveAmount);

        // 2. FIX: use proper ID handling (NO unsafe casting)
        Long senderId = transaction.getSenderId();
        Long recipientId = transaction.getRecipientId();

        if (senderId == null || recipientId == null) return;

        UserRecord sender = userRepository.findById(senderId).orElse(null);
        UserRecord recipient = userRepository.findById(recipientId).orElse(null);

        // 3. IMPORTANT: do NOT silently fail
        if (sender == null || recipient == null) {
            System.out.println("User missing. senderId=" + senderId + " recipientId=" + recipientId);
            return;
        }

        // 4. Update balances
        sender.setBalance(sender.getBalance() - transaction.getAmount());

        recipient.setBalance(
                recipient.getBalance()
                        + transaction.getAmount()
                        + incentiveAmount
        );

        // 5. Persist changes
        userRepository.save(sender);
        userRepository.save(recipient);

        // optional debug
        System.out.println("Processed transaction: " + transaction);
    }
}

