package com.example.turnwise;

public class QueueToken {
    private final String queueName;
    private final int tokenNumber;
    private final int waiting;
    private final int avgMinutes;
    private final boolean open;

    public QueueToken(String queueName, int tokenNumber, int waiting,
                      int avgMinutes, boolean open) {
        this.queueName = queueName;
        this.tokenNumber = tokenNumber;
        this.waiting = waiting;
        this.avgMinutes = avgMinutes;
        this.open = open;
    }

    public String getQueueName() { return queueName; }
    public int getTokenNumber() { return tokenNumber; }
    public int getWaiting() { return waiting; }
    public boolean isOpen() { return open; }

    public int getEstimatedWait() {
        return Math.max(0, tokenNumber - 1) * avgMinutes;
    }
}
