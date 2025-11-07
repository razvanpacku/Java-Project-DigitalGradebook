package com.unibuc.pao;

public abstract class User implements HasPrimaryKey {

    private final int id;
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private final Role role;

    public User(int id, String username, String email, String password, String firstName, String lastName, Role role) {
        this.id = id;
        if(username == null) username = email;
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    @Override
    public int getId(){
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Role getRole() {
        return role;
    }

    public void changeDetails(UserDetails newDetails, User requester) throws InvalidUserException {
        if(this.id != requester.id && requester.role != Role.ADMIN) {
            throw new InvalidUserException("You are not allowed to change the details of this user.");
        }
        this.username = newDetails.username;
        this.email = newDetails.email;
        this.password = newDetails.password;
        this.firstName = newDetails.firstName;
        this.lastName = newDetails.lastName;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + "\n"+
                "\nUsername: " + username +
                "\nEmail: " + email +
                "\nPassword: " + "*".repeat(password.length());
    }
}
