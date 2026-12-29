package com.supportsphere.service;

import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;

import java.util.function.Predicate;

public final class CaseFilters {
    private CaseFilters() { }

    public static Predicate<SupportCase> hasStatus(CaseStatus status) {
        return c -> c.getStatus() == status;
    }

    public static Predicate<SupportCase> atLeast(Priority priority) {
        return c -> c.getPriority().compareTo(priority)  >= 0;
    }

    public static Predicate<SupportCase> unassigned() {
        return c -> c.getAssignee() == null;
    }

    public static Predicate<SupportCase> mentions(String word) {
        String w = word.toLowerCase();
        return c -> c.getTitle().toLowerCase().contains(w) || c.getDescription().toLowerCase().contains(w);
    }
}
