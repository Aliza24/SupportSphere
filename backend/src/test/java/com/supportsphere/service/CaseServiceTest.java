package com.supportsphere.service;

import com.supportsphere.exception.CaseNotFoundException;
import com.supportsphere.exception.InvalidStatusChangeException;
import com.supportsphere.model.Agent;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;
import com.supportsphere.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaseServiceTest {
    private static final Instant START = Instant.parse("2026-12-27T09:00:00Z");

    private CaseService service;
    private Customer customer;

    @BeforeEach
    void setUp() {
        service = new CaseService(new InMemoryRepository<>(), Clock.fixed(START, ZoneOffset.UTC));
        customer = new Customer("Riya", "riya@example.com");
        customer.setId(1L);
    }

    @Test
    void newCaseIsOpenWithMediumPriorityByDefault() {
        SupportCase supportCase = service.createCase(customer, "Help", "Something broke");
        assertEquals(CaseStatus.OPEN, supportCase.getStatus());
        assertEquals(Priority.MEDIUM, supportCase.getPriority());
    }

    @Test
    void cannotJumpFromOpenToResolved() {
        SupportCase supportCase = service.createCase(customer, "Help", "Something broke");
        assertThrows(InvalidStatusChangeException.class,
                () -> service.changeStatus(supportCase.getId(), CaseStatus.RESOLVED));
    }

    @Test
    void missingCaseThrowsNotFound() {
        assertThrows(CaseNotFoundException.class, () -> service.getCase(42L));
    }

    @Test
    void urgentCaseIsOverdueAfterFourHours() {
        SupportCase supportCase = service.createCase(customer, "Help", "Broken", Priority.URGENT);
        assertFalse(supportCase.isOverdue(START.plus(Duration.ofHours(3))));
        assertTrue(supportCase.isOverdue(START.plus(Duration.ofHours(5))));
    }

    @Test
    void leastLoadedPicksTheAgentWithFewestCases() {
        Agent busy = new Agent("Busy", "busy@support.com");
        busy.setId(10L);
        Agent free = new Agent("Free", "free@support.com");
        free.setId(11L);

        SupportCase first = service.createCase(customer, "One", "x");
        service.assign(first.getId(), busy);
        SupportCase second = service.createCase(customer, "Two", "x");

        Agent picked = service.autoAssign(second.getId(), List.of(busy, free), new LeastLoadedStrategy());
        assertEquals(free, picked);
    }
}