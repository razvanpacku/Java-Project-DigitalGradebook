package com.unibuc.pao;

import com.unibuc.pao.DAO.UserDAO;

import java.util.Optional;

public class UserService {
    private final Database db;
    private User currentUser = null;

    public UserService(Database database) {
        this.db = database;
    }

    public int login(String email, String password) throws UserServiceException {
        //Optional<User> searchedUser = this.db.users.stream().filter(user -> user.getEmail().equals(email)).findFirst();
        Optional<User> searchedUser = UserDAO.getUserByEmail(email);
        if(searchedUser.isEmpty()) {
            throw new MissingDataException("Email " + email + " not found");
        }
        else if(!password.equals(searchedUser.get().getPassword())){
            throw new InvalidLoginException("Wrong password");
        }
        else {
            this.currentUser = searchedUser.get();
            return currentUser.getId();
        }
    }

    public void changeUsername(String username) throws UserServiceException {
        if(username.length() < 3 || username.length() > 32) {
            throw new InvalidDataFormat("Username must be between 3 and 32 characters");
        }
        if (this.currentUser == null) {
            throw new MissingDataException("Not logged in");
        }
        else {
            if(db.isUsernameTaken(username)) {
                throw new InvalidLoginException(username + " is already taken.");
            }
            else{
                UserDetails newDetails = new UserDetails(currentUser);
                newDetails.username = username;
                currentUser.changeDetails(newDetails, currentUser);
                db.updateUser(currentUser);
            }
        }
    }

    public void changePassword(String password, User changed) throws UserServiceException {
        if(!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,255}$")) {
            throw new InvalidDataFormat("Password must have minimum 8 and maximum 255 characters, at least one uppercase letter, one lowercase letter, one number and one special character:");
        }
        if (this.currentUser == null) {
            throw new MissingDataException("Not logged in");
        }
        else if(changed.getId() != currentUser.getId() && currentUser.getRole() != Role.ADMIN) {
            throw new InvalidUserException("Missing privileges.");
        }
        else {
            UserDetails newDetails = new UserDetails(currentUser);
            newDetails.password = password;
            changed.changeDetails(newDetails, currentUser);
            db.updateUser(changed);
        }
    }

    public int createUser(String email, String password, String firstName, String lastName, Role role, Group group, int joinYear) throws UserServiceException {
        return db.createUser(email, password, firstName, lastName, role, group, joinYear);
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    public boolean isEmailTaken(String email) {
        return db.isEmailTaken(email);
    }
}
