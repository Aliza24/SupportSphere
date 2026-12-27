package com.supportsphere.model;

import java.time.Duration;

public enum Priority {
    LOW(Duration.ofHours(72)),
    MEDIUM(Duration.ofHours(24)),
    HIGH(Duration.ofHours(8)),
    URGENT(Duration.ofHours(4));

    private final Duration responseTime;

    Priority(Duration responseTime)
    {
        this.responseTime = responseTime;
    }

    public Duration responseTime()
    {
        return responseTime;
    }
}
