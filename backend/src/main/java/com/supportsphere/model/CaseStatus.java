package com.supportsphere.model;

import java.awt.desktop.OpenFilesEvent;

public enum CaseStatus {
    OPEN, IN_PROGRESS, RESOLVED, CLOSED;

    public boolean canMoveTo(CaseStatus next) {
        switch (this) {
            case OPEN:
                return next == IN_PROGRESS || next == CLOSED;
            case IN_PROGRESS:
                return next == RESOLVED || next == OPEN;
            case RESOLVED:
                return next == CLOSED || next == IN_PROGRESS;
            default:
                return false;
        }
    }
}