package project8;

/**
 * Base class for the four role menus. run() is the same for every menu,
 * but each subclass supplies its own title, options and actions.
 */
public abstract class Menu {
    protected CareerSystem system;
    protected InputHelper input;

    public Menu(CareerSystem system, InputHelper input) {
        this.system = system;
        this.input = input;
    }

    protected abstract String getTitle();

    protected abstract String[] getOptions();

    protected abstract void handleChoice(int choice) throws CareerException;

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("========== " + getTitle() + " ==========");
            String[] options = getOptions();
            for (int i = 0; i < options.length; i++) {
                System.out.println((i + 1) + ". " + options[i]);
            }
            System.out.println("0. Logout");
            int choice = input.readInt("Choose an option", 0, options.length);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            try {
                handleChoice(choice);
                system.saveData();
            } catch (CareerException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ===================== shared printing methods =====================

    protected void printOpportunities(Opportunity[] list) {
        if (list.length == 0) {
            System.out.println("No postings found.");
            return;
        }
        System.out.printf("%-4s %-11s %-36s %-26s %-12s %s%n", "ID", "Type", "Title", "Employer", "Deadline", "Status");
        for (Opportunity o : list) {
            System.out.printf("%-4d %-11s %-36s %-26s %-12s %s%n", o.getId(), o.getType(), o.getTitle(),
                    system.getEmployerName(o.getEmployerId()), o.getDeadline(), o.getStatus());
        }
    }

    protected void printApplications(Application[] list) {
        if (list.length == 0) {
            System.out.println("No applications.");
            return;
        }
        System.out.printf("%-4s %-18s %-36s %-12s %s%n", "ID", "Student", "Posting", "Applied", "Status");
        for (Application a : list) {
            Opportunity o = system.findOpportunity(a.getOpportunityId());
            System.out.printf("%-4d %-18s %-36s %-12s %s%n", a.getId(), system.getUserName(a.getStudentId()),
                    o.getTitle(), a.getDateApplied(), a.getStatus());
        }
    }

    protected void printApplicationHistory(Application a) {
        Opportunity o = system.findOpportunity(a.getOpportunityId());
        System.out.println("Application #" + a.getId() + ": " + system.getUserName(a.getStudentId()) + " - "
                + o.getTitle() + " at " + system.getEmployerName(o.getEmployerId()));
        for (String entry : a.getHistoryEntries()) {
            System.out.println("   " + entry);
        }
    }

    protected void printEvents(CareerEvent[] list) {
        if (list.length == 0) {
            System.out.println("No events.");
            return;
        }
        System.out.printf("%-4s %-12s %-38s %-11s %-6s %-10s %s%n", "ID", "Type", "Title", "Date", "Time", "Status", "Seats");
        for (CareerEvent e : list) {
            // getEventType() is different for fairs and workshops (polymorphism)
            System.out.printf("%-4d %-12s %-38s %-11s %-6s %-10s %d/%d%n", e.getId(), e.getEventType(), e.getTitle(),
                    e.getDate(), e.getTime(), e.getStatus(), system.countRegistrations(e.getId()), e.getCapacity());
        }
    }

    protected void printAssignments(MentorshipAssignment[] list) {
        if (list.length == 0) {
            System.out.println("No mentorships.");
            return;
        }
        System.out.printf("%-4s %-18s %-18s %-11s %-10s %s%n", "ID", "Student", "Mentor", "Started", "Status", "Match");
        for (MentorshipAssignment a : list) {
            System.out.printf("%-4d %-18s %-18s %-11s %-10s %d%n", a.getId(), system.getUserName(a.getStudentId()),
                    system.getUserName(a.getMentorId()), a.getStartDate(), a.getStatus(), a.getMatchScore());
        }
    }

    protected void printSessions(MentoringSession[] list) {
        if (list.length == 0) {
            System.out.println("No sessions.");
            return;
        }
        for (MentoringSession s : list) {
            MentorshipAssignment a = system.findAssignment(s.getAssignmentId());
            System.out.printf("#%d  %s %s (%d min)  %s with %s  [%s]  %s%n", s.getId(), s.getDate(), s.getTime(),
                    s.getMinutes(), system.getUserName(a.getMentorId()), system.getUserName(a.getStudentId()),
                    s.getStatus(), s.getTopic());
            if (!s.getNotes().isEmpty()) {
                System.out.println("      Notes: " + s.getNotes());
            }
        }
    }

    protected void printRequests(MentorshipRequest[] list) {
        if (list.length == 0) {
            System.out.println("No mentorship requests.");
            return;
        }
        for (MentorshipRequest r : list) {
            System.out.printf("#%d  %s -> %s  (%s)  [%s]%n", r.getId(), system.getUserName(r.getStudentId()),
                    system.getUserName(r.getMentorId()), r.getDateRequested(), r.getStatus());
            System.out.println("      Message: " + r.getMessage());
            if (!r.getResponse().isEmpty()) {
                System.out.println("      Reply  : " + r.getResponse());
            }
        }
    }
}
