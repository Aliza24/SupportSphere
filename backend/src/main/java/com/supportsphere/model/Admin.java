package com.supportsphere.model;

public class Admin extends User{
    public Admin(String name, String email) {
        super(name, email);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public boolean canView(SupportCase supportcase) {
        return true;
    }
}
