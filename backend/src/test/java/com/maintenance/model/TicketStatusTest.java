package com.maintenance.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TicketStatusTest {

    @Test
    void permitsForwardStatusMovementIncludingDirectClose() {
        assertTrue(TicketStatus.IN_PROGRESS.isForwardFrom(TicketStatus.OPEN));
        assertTrue(TicketStatus.CLOSED.isForwardFrom(TicketStatus.OPEN));
        assertTrue(TicketStatus.CLOSED.isForwardFrom(TicketStatus.IN_PROGRESS));
    }

    @Test
    void rejectsBackwardStatusMovement() {
        assertFalse(TicketStatus.OPEN.isForwardFrom(TicketStatus.IN_PROGRESS));
        assertFalse(TicketStatus.IN_PROGRESS.isForwardFrom(TicketStatus.CLOSED));
    }
}
