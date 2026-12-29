package com.supportsphere.service;

import com.supportsphere.model.CaseStatus;

import java.util.Map;

public record CaseStats(long total, Map<CaseStatus, Long> byStatus, double resolvedPercent, long overdue){ }