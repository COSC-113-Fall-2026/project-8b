package project8;

public class AdminMenu extends Menu {
    private Admin admin;

    public AdminMenu(CareerSystem system, InputHelper input, Admin admin) {
        super(system, input);
        this.admin = admin;
    }

    @Override
    protected String getTitle() {
        return "Administrator Menu (" + admin.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "List all users",
            "Add a Career Services Coordinator",
            "Add an administrator",
            "Reset a user's password",
            "System summary"
        };
    }

    @Override
    protected void handleChoice(int choice) throws CareerException {
        switch (choice) {
            case 1:
                System.out.printf("%-5s %-20s %-12s %s%n", "ID", "Name", "Role", "Email");
                // users is an array of Person, but each one prints its own role (polymorphism)
                for (Person p : system.getUsers()) {
                    System.out.println(p);
                }
                break;
            case 2: {
                Coordinator c = system.addCoordinator(input.readRequired("Name"), input.readRequired("Email"),
                        input.readRequired("Username"), input.readRequired("Password"), input.readLine("Department"));
                System.out.println("Coordinator account #" + c.getId() + " created.");
                break;
            }
            case 3: {
                Admin a = system.addAdmin(input.readRequired("Name"), input.readRequired("Email"),
                        input.readRequired("Username"), input.readRequired("Password"));
                System.out.println("Admin account #" + a.getId() + " created.");
                break;
            }
            case 4:
                system.resetPassword(input.readInt("User ID"), input.readRequired("New password"));
                System.out.println("Password reset.");
                break;
            case 5:
                System.out.println("Users          : " + system.getUsers().length
                        + " (" + system.getStudents().length + " students, " + system.getMentors().length + " mentors)");
                System.out.println("Employers      : " + system.getEmployers().length);
                System.out.println("Postings       : " + system.getOpportunities().length);
                System.out.println("Applications   : " + system.getApplications().length);
                System.out.println("Events         : " + system.getEvents().length);
                System.out.println("Registrations  : " + system.getRegistrations().length);
                System.out.println("Programs       : " + system.getPrograms().length);
                System.out.println("Mentorships    : " + system.getAssignments().length);
                System.out.println("Sessions       : " + system.getSessions().length);
                break;
        }
    }
}
