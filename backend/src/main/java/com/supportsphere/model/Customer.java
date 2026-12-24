package com.supportsphere.model;

public class Customer extends User{
    public Customer(String name, String email) {
        super(name, email);
    }

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    @Override
    public boolean canView(SupportCase supportcase) {
        return supportcase.getCustomer().equals(this);
    }
}
