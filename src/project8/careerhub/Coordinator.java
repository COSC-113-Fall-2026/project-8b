package project8;

/**
 * Career Services Coordinator - manages postings, employers, events and mentorship programs.
 */
public class Coordinator extends Person {
    private String department;

    public Coordinator(int id, String name, String email, String username, String password, String department) {
        super(id, name, email, username, password);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Coordinator";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Dept     : " + department);
    }

    // staff.txt line: ROLE|id|username|password|name|email|department
    @Override
    public String toFileString() {
        return "COORDINATOR|" + getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName()
                + "|" + getEmail() + "|" + department;
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
