package com.supportsphere.service;

import com.supportsphere.exception.CaseNotFoundException;
import com.supportsphere.exception.SupportSphereException;
import com.supportsphere.model.Agent;
import com.supportsphere.model.CaseEvent;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;
import com.supportsphere.model.User;
import com.supportsphere.repository.Repository;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class CaseService {
    private final Repository<SupportCase> cases;
    private final Clock clock;
    private final List<CaseEvent> history = new ArrayList<>();

    public CaseService(Repository<SupportCase> cases, Clock clock) {
        this.cases = cases;
        this.clock = clock;
    }

    public CaseService(Repository<SupportCase> cases) { this(cases, Clock.systemUTC()); }

    public SupportCase createCase(Customer customer, String title, String description, Priority priority) {
        SupportCase saved = cases.save(SupportCase.builder()
                .title(title)
                .description(description)
                .customer(customer)
                .priority(priority)
                .createdAt(clock.instant())
                .build());
        history.add(new CaseEvent.Created(saved.getId(), saved.getTitle(), clock.instant()));
        return saved;
    }

    public SupportCase createCase(Customer customer, String title, String description) {
        return createCase(customer, title, description, Priority.MEDIUM);
    }

    public Optional<SupportCase> findCase(Long id) { return cases.findById(id); }

    public SupportCase getCase(Long id) {
        return cases.findById(id).orElseThrow(() -> new CaseNotFoundException(id));
    }

    public void assign(Long caseId, Agent agent) {
        getCase(caseId).assignTo(agent);
        history.add(new CaseEvent.Assigned(caseId, agent.getName(), clock.instant()));
    }

    public Agent autoAssign(Long caseId, List<Agent> agents, AssignmentStrategy strategy) {
        Agent agent = strategy.pick(agents, find(CaseFilters.hasStatus(CaseStatus.IN_PROGRESS)));
        assign(caseId, agent);
        return agent;
    }

    public void changeStatus(Long caseId, CaseStatus next) {
        SupportCase supportCase = getCase(caseId);
        CaseStatus from = supportCase.getStatus();
        supportCase.changeStatus(next);
        history.add(new CaseEvent.StatusChanged(caseId, from, next, clock.instant()));
    }

    public void comment(Long caseId, User author, String text) {
        SupportCase supportCase = getCase(caseId);
        if (!author.canView(supportCase)) {
            throw new SupportSphereException(author.getName() + " cannot comment on case " + caseId);
        }
        supportCase.addComment(author, text);
    }

    public List<SupportCase> find(Predicate<SupportCase> filter) {
        return cases.findAll().stream().filter(filter).sorted().toList();
    }

    public List<SupportCase> visibleTo(User user) { return find(user::canView); }

    public List<SupportCase> unassignedQueue() {
        return cases.findAll().stream()
                .filter(CaseFilters.unassigned().and(CaseFilters.hasStatus(CaseStatus.OPEN)))
                .sorted(new PriorityComparator())
                .toList();
    }

    public CaseStats stats() {
        List<SupportCase> all = cases.findAll();
        Instant now = clock.instant();
        Map<CaseStatus, Long> byStatus = all.stream()
                .collect(Collectors.groupingBy(SupportCase::getStatus,
                        () -> new EnumMap<>(CaseStatus.class), Collectors.counting()));
        long done = byStatus.getOrDefault(CaseStatus.RESOLVED, 0L) + byStatus.getOrDefault(CaseStatus.CLOSED, 0L);
        double percent = all.isEmpty() ? 0 : done * 100.0 / all.size();
        long overdue = all.stream().filter(c -> c.isOverdue(now)).count();
        return new CaseStats(all.size(), byStatus, percent, overdue);
    }

    public List<CaseSummary> summaries() {
        return cases.findAll().stream().sorted().map(CaseSummary::from).toList();
    }

    public List<CaseEvent> history() { return List.copyOf(history); }

    public static String describe(CaseEvent event) {
        return switch (event) {
            case CaseEvent.Created(Long id, String title, Instant at) -> "Case #" + id + " created: " + title;
            case CaseEvent.Assigned a -> "Case #" + a.caseId() + " assigned to " + a.agentName();
            case CaseEvent.StatusChanged s -> "Case #" + s.caseId() + " moved " + s.from() + " -> " + s.to();
        };
    }
}