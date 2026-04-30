package com.jpmc.midascore.foundation;

public class Transaction {

    private long senderId;
    private long recipientId;
    private double amount;
    private double incentive;

    public Transaction() {}

    public long getSenderId() {
        return senderId;
    }

    public long getRecipientId() {
        return recipientId;
    }

    public double getAmount() {
        return amount;
    }

    public double getIncentive() {
        return incentive;
    }

    public void setIncentive(double incentive) {
        this.incentive = incentive;
    }
}
