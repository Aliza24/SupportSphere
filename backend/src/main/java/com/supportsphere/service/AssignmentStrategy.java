package com.supportsphere.service;

import com.supportsphere.model.Agent;
import com.supportsphere.model.SupportCase;

import java.util.List;

@FunctionalInterface
public interface AssignmentStrategy {
    Agent pick(List<Agent> agents, List<SupportCase> activeCases);
}