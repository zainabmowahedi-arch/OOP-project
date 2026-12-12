package quiz.model;

import java.io.Serializable;

// General user of the system. Professor and Student are kinds of User.
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String name;
    private String password;   // private, and there is no getter: nobody can read it

    public User(String userId, String name, String password) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must have at least 4 characters.");
        }
        this.userId = userId;
        this.name = name;
        this.password = password;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    // Encapsulation: other classes can only ask "is this the right password?"
    public boolean checkPassword(String attempt) {
        return password != null && password.equals(attempt);
    }

    // Each kind of user shows its information in its own way.
    public abstract void displayInfo();
}