package com.example.turnwise;

import java.util.Locale;

public class QueueItem {
    private final long id;
    private String name;
    private int waiting;
    private int avgMinutes;
    private boolean open;
    private String ownerName;

    public QueueItem(long id, String name, int waiting, int avgMinutes, boolean open) {
        this(id, name, waiting, avgMinutes, open, "");
    }

    public QueueItem(long id, String name, int waiting, int avgMinutes,
                     boolean open, String ownerName) {
        this.id = id;
        this.name = name;
        this.waiting = waiting;
        this.avgMinutes = avgMinutes;
        this.open = open;
        this.ownerName = ownerName == null ? "" : ownerName.trim();
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getWaiting() { return waiting; }
    public int getAvgMinutes() { return avgMinutes; }
    public boolean isOpen() { return open; }
    public String getOwnerName() { return ownerName; }

    public void setName(String name) { this.name = name; }
    public void setWaiting(int waiting) { this.waiting = waiting; }
    public void setAvgMinutes(int avgMinutes) { this.avgMinutes = avgMinutes; }
    public void setOpen(boolean open) { this.open = open; }
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName == null ? "" : ownerName.trim();
    }

    /** Estimated wait for a new token, in minutes. */
    public int getEstimatedWait() {
        return waiting * avgMinutes;
    }

    public boolean isOwnedBy(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            return false;
        }
        if (!this.ownerName.isEmpty()) {
            return this.ownerName.equalsIgnoreCase(ownerName.trim());
        }
        return name.toLowerCase(Locale.ROOT)
                .contains(ownerName.trim().toLowerCase(Locale.ROOT));
    }
}