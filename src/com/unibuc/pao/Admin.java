package com.unibuc.pao;

public class Admin extends User {

    public Admin(int id, String username, String email, String password, String firstName, String lastName) {
        super(id, username, email, password, firstName, lastName, Role.ADMIN);
    }
}
