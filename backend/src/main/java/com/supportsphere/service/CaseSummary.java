package com.supportsphere.service;

import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;

public record CaseSummary(Long id, String title, Priority priority, CaseStatus status, String assignee) {
    public static CaseSummary from(SupportCase c) {
        String who = c.getAssignee() == null ? "unassigned" : c.getAssignee().getName();
        return new CaseSummary(c.getId(), c.getTitle(), c.getPriority(), c.getStatus(), who);
    }
}