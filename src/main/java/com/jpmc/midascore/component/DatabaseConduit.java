package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.service.IncentiveClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConduit {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IncentiveClient incentiveClient;

    public void processTransaction(Transaction transaction) {

        // FIX: cast long → Integer
        UserRecord sender =
                userRepository.findById((int) transaction.getSenderId()).orElse(null);

        UserRecord receiver =
                userRepository.findById((int) transaction.getRecipientId()).orElse(null);

        if (sender == null || receiver == null) return;

        // validation
        if (sender.getBalance() < transaction.getAmount()) return;

        // incentive API
        double incentive = incentiveClient.getIncentive(transaction);
        transaction.setIncentive(incentive);

        // update balances
        sender.setBalance(sender.getBalance() - transaction.getAmount());

        receiver.setBalance(
                receiver.getBalance()
                        + transaction.getAmount()
                        + incentive
        );

        // save
        userRepository.save(sender);
        userRepository.save(receiver);
    }
}
