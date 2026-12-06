package project8;

/**
 * System administrator - manages user accounts.
 */
public class Admin extends Person {

    public Admin(int id, String name, String email, String username, String password) {
        super(id, name, email, username, password);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String toFileString() {
        return "ADMIN|" + getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName()
                + "|" + getEmail() + "|";
    }
}
