package com.supportsphere.model;

import java.time.Instant;

public sealed interface CaseEvent permits CaseEvent.Created, CaseEvent.Assigned, CaseEvent.StatusChanged {
    Long caseId();
    Instant at();

    record Created(Long caseId, String title, Instant at) implements CaseEvent { }
    record Assigned(Long caseId, String agentName, Instant at) implements CaseEvent { }
    record StatusChanged(Long caseId, CaseStatus from, CaseStatus to, Instant at) implements CaseEvent { }
}