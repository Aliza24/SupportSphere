package com.supportsphere.service;

import com.supportsphere.exception.CaseNotFoundException;
import com.supportsphere.exception.InvalidStatusChangeException;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;
import com.supportsphere.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CaseServiceTest {
    private CaseService service;
    private Customer customer;

    @BeforeEach
    void setUp() {
        service = new CaseService(new InMemoryRepository<>());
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
}