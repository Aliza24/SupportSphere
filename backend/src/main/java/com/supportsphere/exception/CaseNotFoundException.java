package com.supportsphere.exception;

public class CaseNotFoundException extends SupportSphereException{
    public CaseNotFoundException(Long id) {
        super("Case " + id + " not found");
    }
}
