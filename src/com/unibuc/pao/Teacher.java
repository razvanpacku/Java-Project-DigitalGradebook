package com.unibuc.pao;

public class Teacher extends User{
    public Teacher(int id, String username, String email, String password, String firstName, String lastName) {
        super(id, username, email, password, firstName, lastName, Role.TEACHER);
    }
}
