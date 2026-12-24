package com.supportsphere.model;

public abstract class User extends BaseEntity{
    private final String name;
    private final String email;

    protected User(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email is required");
        }

        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public abstract Role getRole();
    public abstract boolean canView(SupportCase supportCase);

    @Override
    public String toString() {
        return getRole() + " " + name;
    }
}