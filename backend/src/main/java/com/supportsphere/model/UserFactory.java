package com.supportsphere.model;

public final class UserFactory {
    private UserFactory() { }

    public static User create(Role role, String name, String email) {
        return switch (role) {
            case CUSTOMER -> new Customer(name, email);
            case AGENT -> new Agent(name, email);
            case ADMIN -> new Admin(name, email);
        };
    }
}