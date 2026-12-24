package com.supportsphere.service;

import com.supportsphere.model.SupportCase;

import java.util.Comparator;

public class PriorityComparator implements Comparator<SupportCase> {
    @Override
    public int compare(SupportCase a, SupportCase b) {
        int byPriority = b.getPriority().compareTo(a.getPriority());
        return byPriority != 0 ? byPriority : Long.compare(a.getId(), b.getId());
    }
}