package com.unibuc.pao;

public class UserDetails{
    public String username;
    public String password;
    public String firstName;
    public String lastName;
    public String email;

    public UserDetails(User user){
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = user.getEmail();
    }
}
