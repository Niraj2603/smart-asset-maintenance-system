package com.maintenance.model;

public enum TicketStatus {
    OPEN(0),
    IN_PROGRESS(1),
    CLOSED(2);

    private final int rank;

    TicketStatus(int rank) {
        this.rank = rank;
    }

    public boolean isForwardFrom(TicketStatus current) {
        return this.rank >= current.rank;
    }
}
