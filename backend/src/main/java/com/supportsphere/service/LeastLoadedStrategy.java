package com.supportsphere.service;

import com.supportsphere.model.Agent;
import com.supportsphere.model.SupportCase;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LeastLoadedStrategy implements AssignmentStrategy {
    @Override
    public Agent pick(List<Agent> agents, List<SupportCase> activeCases) {
        Map<Agent, Long> load = activeCases.stream()
                .filter(c -> c.getAssignee() != null)
                .collect(Collectors.groupingBy(SupportCase::getAssignee, Collectors.counting()));

        return agents.stream()
                .min(Comparator.comparingLong(a -> load.getOrDefault(a, 0L)))
                .orElseThrow(() -> new IllegalStateException("No agents available"));
    }
}