package com.supportsphere.exception;

import com.supportsphere.model.CaseStatus;

public class InvalidStatusChangeException extends SupportSphereException{
    public InvalidStatusChangeException(String message) {
        super(message);
    }
    public InvalidStatusChangeException(CaseStatus from, CaseStatus to) {
        super("Cannot move a case from " + from + " to " + to);
    }

    //two constructors with different parameters → overloading
}
