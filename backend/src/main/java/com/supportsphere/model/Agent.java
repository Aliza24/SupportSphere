package com.supportsphere.model;

public class Agent extends User{
    public Agent(String name, String email) {
        super(name, email);
    }

    @Override
    public Role getRole() {
        return Role.AGENT;
    }

    @Override
    public boolean canView(SupportCase supportcase) {
        return true;
    }
}
