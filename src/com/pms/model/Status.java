package com.pms.model;

public class Status {
    private int statusId;
    private String statusName;

    public Status(int statusId, String statusName) {
        this.statusId = statusId;
        this.statusName = statusName;
    }

    public int getStatusId() { return statusId; }
    public String getStatusName() { return statusName; }

    @Override
    public String toString() {
        return statusName;
    }
}
