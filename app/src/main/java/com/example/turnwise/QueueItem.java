package com.example.turnwise;

public class QueueItem {
    private final long id;
    private String name;
    private int waiting;
    private int avgMinutes;
    private boolean open;

    public QueueItem(long id, String name, int waiting, int avgMinutes, boolean open) {
        this.id = id;
        this.name = name;
        this.waiting = waiting;
        this.avgMinutes = avgMinutes;
        this.open = open;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getWaiting() { return waiting; }
    public int getAvgMinutes() { return avgMinutes; }
    public boolean isOpen() { return open; }

    public void setName(String name) { this.name = name; }
    public void setWaiting(int waiting) { this.waiting = waiting; }
    public void setAvgMinutes(int avgMinutes) { this.avgMinutes = avgMinutes; }
    public void setOpen(boolean open) { this.open = open; }

    /** Estimated wait for a new token, in minutes. */
    public int getEstimatedWait() {
        return waiting * avgMinutes;
    }
}