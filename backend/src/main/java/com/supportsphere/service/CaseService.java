package com.supportsphere.service;

import com.supportsphere.exception.CaseNotFoundException;
import com.supportsphere.exception.SupportSphereException;
import com.supportsphere.model.Agent;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;
import com.supportsphere.model.User;
import com.supportsphere.repository.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

public class CaseService {
    private final Repository<SupportCase> cases;

    public CaseService(Repository<SupportCase> cases) { this.cases = cases; }

    public SupportCase createCase(Customer customer, String title, String description, Priority priority) {
        return cases.save(new SupportCase(title, description, customer, priority));
    }

    public SupportCase createCase(Customer customer, String title, String description) {
        return createCase(customer, title, description, Priority.MEDIUM);
    }

    public SupportCase getCase(Long id) {
        SupportCase found = cases.findById(id);
        if (found == null) {
            throw new CaseNotFoundException(id);
        }
        return found;
    }

    public void assign(Long caseId, Agent agent) { getCase(caseId).assignTo(agent); }

    public void changeStatus(Long caseId, CaseStatus next) { getCase(caseId).changeStatus(next); }

    public void comment(Long caseId, User author, String text) {
        SupportCase supportCase = getCase(caseId);
        if (!author.canView(supportCase)) {
            throw new SupportSphereException(author.getName() + " cannot comment on case " + caseId);
        }
        supportCase.addComment(author, text);
    }

    public List<SupportCase> visibleTo(User user) {
        List<SupportCase> result = new ArrayList<>();
        for (SupportCase supportCase : cases.findAll()) {
            if (user.canView(supportCase)) {
                result.add(supportCase);
            }
        }
        Collections.sort(result);
        return result;
    }

    public Queue<SupportCase> unassignedQueue() {
        Queue<SupportCase> queue = new PriorityQueue<>(new PriorityComparator());
        for (SupportCase supportCase : cases.findAll()) {
            if (supportCase.getAssignee() == null && supportCase.getStatus() == CaseStatus.OPEN) {
                queue.add(supportCase);
            }
        }
        return queue;
    }

    public Map<CaseStatus, Integer> countByStatus() {
        Map<CaseStatus, Integer> counts = new TreeMap<>();
        for (CaseStatus status : CaseStatus.values()) {
            counts.put(status, 0);
        }
        for (SupportCase supportCase : cases.findAll()) {
            counts.put(supportCase.getStatus(), counts.get(supportCase.getStatus()) + 1);
        }
        return counts;
    }
}