package project8;

import java.time.LocalDate;

public class CoordinatorMenu extends Menu {
    private Coordinator coordinator;

    public CoordinatorMenu(CareerSystem system, InputHelper input, Coordinator coordinator) {
        super(system, input);
        this.coordinator = coordinator;
    }

    @Override
    protected String getTitle() {
        return "Career Services Menu (" + coordinator.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Employers",
            "Internships and job postings",
            "Applications",
            "Career fairs and workshops",
            "Mentorship programs",
            "Mentor matching and mentorship records",
            "Student participation report",
            "View one student's full history"
        };
    }

    @Override
    protected void handleChoice(int choice) throws CareerException {
        switch (choice) {
            case 1: employerMenu(); break;
            case 2: postingMenu(); break;
            case 3: applicationMenu(); break;
            case 4: eventMenu(); break;
            case 5: programMenu(); break;
            case 6: matchingMenu(); break;
            case 7: participationReport(); break;
            case 8: studentHistory(); break;
        }
    }

    // prints a small sub-menu and returns the choice (0 = back)
    private int subMenu(String title, String... options) {
        System.out.println("--- " + title + " ---");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println("0. Back");
        return input.readInt("Choose", 0, options.length);
    }

    // ===================== employers =====================

    private void employerMenu() throws CareerException {
        int choice = subMenu("Employers", "List employers", "Add employer", "Edit employer");
        if (choice == 1) {
            listEmployers();
        } else if (choice == 2) {
            Employer e = new Employer(system.nextEmployerId(), input.readRequired("Company name"),
                    input.readRequired("Industry"), input.readRequired("Location"),
                    input.readLine("Contact person"), input.readLine("Contact email"));
            system.addEmployer(e);
            System.out.println("Employer #" + e.getId() + " added.");
        } else if (choice == 3) {
            Employer e = system.findEmployer(input.readInt("Employer ID"));
            if (e == null) throw new CareerException("No employer with that ID.");
            System.out.println("Press Enter to keep the current value.");
            e.setName(input.readLine("Company name", e.getName()));
            e.setIndustry(input.readLine("Industry", e.getIndustry()));
            e.setLocation(input.readLine("Location", e.getLocation()));
            e.setContactName(input.readLine("Contact person", e.getContactName()));
            e.setContactEmail(input.readLine("Contact email", e.getContactEmail()));
            System.out.println("Employer updated.");
        }
    }

    private void listEmployers() {
        Employer[] list = system.getEmployers();
        if (list.length == 0) {
            System.out.println("No employers yet.");
        }
        for (Employer e : list) {
            System.out.println(e);
        }
    }

    // ===================== postings =====================

    private void postingMenu() throws CareerException {
        int choice = subMenu("Internships and Jobs", "List all postings", "Add an internship", "Add a job posting",
                "View a posting and its applicants", "Change posting status (open/closed/filled)", "Change deadline");
        if (choice == 1) {
            printOpportunities(system.getOpportunities());
        } else if (choice == 2 || choice == 3) {
            addPosting(choice == 2);
        } else if (choice == 4) {
            Opportunity o = system.findOpportunity(input.readInt("Posting ID"));
            if (o == null) throw new CareerException("No posting with that ID.");
            o.displayDetails(system.getEmployerName(o.getEmployerId()));
            System.out.println("Applicants:");
            printApplications(system.getApplicationsForOpportunity(o.getId()));
        } else if (choice == 5) {
            Opportunity o = system.findOpportunity(input.readInt("Posting ID"));
            if (o == null) throw new CareerException("No posting with that ID.");
            System.out.println("1. Open  2. Closed  3. Filled");
            int s = input.readInt("New status", 1, 3);
            o.setStatus(s == 1 ? Opportunity.OPEN : s == 2 ? Opportunity.CLOSED : Opportunity.FILLED);
            System.out.println("Posting is now " + o.getStatus() + ".");
        } else if (choice == 6) {
            Opportunity o = system.findOpportunity(input.readInt("Posting ID"));
            if (o == null) throw new CareerException("No posting with that ID.");
            LocalDate deadline = input.readDate("New deadline");
            if (deadline.isBefore(LocalDate.now())) throw new CareerException("The deadline can't be in the past.");
            o.setDeadline(deadline);
            System.out.println("Deadline changed.");
        }
    }

    private void addPosting(boolean internship) throws CareerException {
        listEmployers();
        int employerId = input.readInt("Employer ID");
        if (system.findEmployer(employerId) == null) throw new CareerException("No employer with that ID. Add the employer first.");
        String title = input.readRequired("Title");
        String description = input.readRequired("Description");
        String location = input.readRequired("Location");
        String[] skills = input.readList("Required skills");
        double minGpa = input.readDouble("Minimum GPA (0 for none)", 0, 4);
        LocalDate deadline = input.readDate("Application deadline");
        if (deadline.isBefore(LocalDate.now())) throw new CareerException("The deadline can't be in the past.");
        int openings = input.readInt("Number of openings", 1, 500);

        Opportunity o;
        if (internship) {
            String duration = input.readRequired("Duration (e.g. Summer 2027, 12 weeks)");
            double pay = input.readDouble("Hourly pay (0 if unpaid)", 0, 1000);
            o = new Internship(system.nextOpportunityId(), title, employerId, description, location, skills,
                    minGpa, deadline, openings, Opportunity.OPEN, duration, pay);
        } else {
            System.out.println("1. Full-time  2. Part-time");
            String jobType = input.readInt("Job type", 1, 2) == 1 ? "Full-time" : "Part-time";
            double salary = input.readDouble("Yearly salary", 0, 1000000);
            o = new Job(system.nextOpportunityId(), title, employerId, description, location, skills,
                    minGpa, deadline, openings, Opportunity.OPEN, jobType, salary);
        }
        system.addOpportunity(o);
        System.out.println(o.getType() + " #" + o.getId() + " posted.");
    }

    // ===================== applications =====================

    private void applicationMenu() throws CareerException {
        int choice = subMenu("Applications", "List all applications", "View an application's history",
                "Update an application's status");
        if (choice == 1) {
            printApplications(system.getApplications());
        } else if (choice == 2) {
            Application a = system.findApplication(input.readInt("Application ID"));
            if (a == null) throw new CareerException("No application with that ID.");
            printApplicationHistory(a);
        } else if (choice == 3) {
            int id = input.readInt("Application ID");
            String[] statuses = Application.COORDINATOR_STATUSES;
            for (int i = 0; i < statuses.length; i++) {
                System.out.println((i + 1) + ". " + statuses[i]);
            }
            String newStatus = statuses[input.readInt("New status", 1, statuses.length) - 1];
            system.updateApplicationStatus(id, newStatus);
            System.out.println("Application #" + id + " is now " + newStatus + ".");
        }
    }

    // ===================== events =====================

    private void eventMenu() throws CareerException {
        int choice = subMenu("Career Fairs and Workshops", "List all events", "Organize a career fair",
                "Organize a workshop", "Add an employer to a career fair", "View an event and its registrations",
                "Record attendance", "Mark an event as completed", "Cancel an event", "Change event capacity");
        switch (choice) {
            case 1:
                printEvents(system.getEvents());
                break;
            case 2:
            case 3:
                createEvent(choice == 2);
                break;
            case 4: {
                CareerEvent e = system.findEvent(input.readInt("Career fair ID"));
                if (!(e instanceof CareerFair)) throw new CareerException("That is not a career fair.");
                listEmployers();
                int employerId = input.readInt("Employer ID");
                if (system.findEmployer(employerId) == null) throw new CareerException("No employer with that ID.");
                CareerFair fair = (CareerFair) e;
                if (fair.hasEmployer(employerId)) throw new CareerException("That employer is already attending.");
                fair.addEmployer(employerId);
                System.out.println("Employer added to the fair.");
                break;
            }
            case 5:
                viewEvent();
                break;
            case 6:
                recordAttendance();
                break;
            case 7:
                system.completeEvent(input.readInt("Event ID"));
                System.out.println("Event completed. Students without attendance were marked as no-shows.");
                break;
            case 8:
                system.cancelEvent(input.readInt("Event ID"));
                System.out.println("Event cancelled.");
                break;
            case 9:
                int eventId = input.readInt("Event ID");
                system.changeCapacity(eventId, input.readInt("New capacity", 1, 10000));
                System.out.println("Capacity changed.");
                break;
        }
    }

    private void createEvent(boolean fair) throws CareerException {
        String title = input.readRequired("Title");
        LocalDate date = input.readDate("Date");
        if (!date.isAfter(LocalDate.now())) throw new CareerException("The event date must be in the future.");
        String time = input.readTime("Start time");
        String location = input.readRequired("Location");
        int capacity = input.readInt("Capacity (max students)", 1, 10000);
        String description = input.readLine("Description");

        CareerEvent e;
        if (fair) {
            e = new CareerFair(system.nextEventId(), title, date, time, location, capacity,
                    CareerEvent.SCHEDULED, description, new int[0]);
        } else {
            String presenter = input.readRequired("Presenter");
            String topic = input.readRequired("Topic (e.g. Resume writing, Interview skills)");
            e = new Workshop(system.nextEventId(), title, date, time, location, capacity,
                    CareerEvent.SCHEDULED, description, presenter, topic);
        }
        system.addEvent(e);
        System.out.println(e.getEventType() + " #" + e.getId() + " created.");
    }

    private void viewEvent() throws CareerException {
        CareerEvent e = system.findEvent(input.readInt("Event ID"));
        if (e == null) throw new CareerException("No event with that ID.");
        e.displayDetails();
        if (e instanceof CareerFair) {
            for (int id : ((CareerFair) e).getEmployerIds()) {
                System.out.println("     - " + system.getEmployerName(id));
            }
        }
        System.out.println("Registered: " + system.countRegistrations(e.getId()) + " of " + e.getCapacity());
        for (EventRegistration r : system.getRegistrationsForEvent(e.getId())) {
            System.out.printf("   Student %-5d %-20s %s%n", r.getStudentId(), system.getUserName(r.getStudentId()), r.getStatus());
        }
    }

    private void recordAttendance() throws CareerException {
        int eventId = input.readInt("Event ID");
        if (system.findEvent(eventId) == null) throw new CareerException("No event with that ID.");
        EventRegistration[] regs = system.getRegistrationsForEvent(eventId);
        for (EventRegistration r : regs) {
            if (r.isActive()) {
                boolean attended = input.readYesNo("Did " + system.getUserName(r.getStudentId()) + " attend?");
                system.markAttendance(eventId, r.getStudentId(), attended);
            }
        }
        System.out.println("Attendance saved.");
    }

    // ===================== mentorship programs =====================

    private void programMenu() throws CareerException {
        int choice = subMenu("Mentorship Programs", "List programs", "Create a program", "Activate / deactivate a program");
        if (choice == 1) {
            MentorshipProgram[] list = system.getPrograms();
            if (list.length == 0) System.out.println("No programs yet.");
            for (MentorshipProgram p : list) {
                System.out.println(p);
            }
        } else if (choice == 2) {
            String name = input.readRequired("Program name");
            String description = input.readLine("Description");
            LocalDate start = input.readDate("Start date");
            LocalDate end = input.readDate("End date");
            if (end.isBefore(start)) throw new CareerException("End date must be after the start date.");
            int max = input.readInt("Maximum number of students", 1, 1000);
            MentorshipProgram p = new MentorshipProgram(system.nextProgramId(), name, description, start, end, max, true);
            system.addProgram(p);
            System.out.println("Program #" + p.getId() + " created.");
        } else if (choice == 3) {
            MentorshipProgram p = system.findProgram(input.readInt("Program ID"));
            if (p == null) throw new CareerException("No program with that ID.");
            p.setActive(!p.isActive());
            System.out.println(p.getName() + " is now " + (p.isActive() ? "active." : "inactive."));
        }
    }

    // ===================== matching and records =====================

    private void matchingMenu() throws CareerException {
        int choice = subMenu("Mentor Matching", "Suggest mentors for a student", "Assign a mentor to a student",
                "All mentorship assignments", "All mentorship requests", "All mentoring sessions", "End a mentorship");
        if (choice == 1) {
            Student s = system.findStudent(input.readInt("Student ID"));
            if (s == null) throw new CareerException("No student with that ID.");
            System.out.println("Interests: " + FileManager.joinList(s.getInterests()) + "  Skills: " + FileManager.joinList(s.getSkills()));
            Mentor[] matches = system.findMatchingMentors(s);
            if (matches.length == 0) System.out.println("No available mentors match this student.");
            for (Mentor m : matches) {
                System.out.println("Score " + system.calculateMatchScore(s, m) + "  " + m);
            }
        } else if (choice == 2) {
            int studentId = input.readInt("Student ID");
            int mentorId = input.readInt("Mentor ID");
            int programId = input.readInt("Program ID (0 for none)");
            MentorshipAssignment a = system.assignMentor(studentId, mentorId, programId);
            System.out.println("Mentorship #" + a.getId() + " created with match score " + a.getMatchScore() + ".");
        } else if (choice == 3) {
            printAssignments(system.getAssignments());
        } else if (choice == 4) {
            printRequests(system.getRequests());
        } else if (choice == 5) {
            printSessions(system.getSessions());
        } else if (choice == 6) {
            system.endMentorship(input.readInt("Mentorship ID"));
            System.out.println("Mentorship ended.");
        }
    }

    // ===================== reports =====================

    private void participationReport() {
        System.out.printf("%-6s %-20s %-22s %5s %7s %8s %8s %7s%n",
                "ID", "Student", "Major", "Apps", "Events", "Attended", "No-shows", "Mentor");
        for (Student s : system.getStudents()) {
            int events = 0, attended = 0, noShows = 0;
            for (EventRegistration r : system.getRegistrationsForStudent(s.getId())) {
                if (r.isActive()) events++;
                if (r.getStatus().equals(EventRegistration.ATTENDED)) attended++;
                if (r.getStatus().equals(EventRegistration.NO_SHOW)) noShows++;
            }
            boolean hasMentor = false;
            for (MentorshipAssignment a : system.getAssignmentsForStudent(s.getId())) {
                if (a.isActive()) hasMentor = true;
            }
            System.out.printf("%-6d %-20s %-22s %5d %7d %8d %8d %7s%n", s.getId(), s.getName(), s.getMajor(),
                    system.getApplicationsForStudent(s.getId()).length, events, attended, noShows, hasMentor ? "Yes" : "No");
        }
    }

    private void studentHistory() throws CareerException {
        Student s = system.findStudent(input.readInt("Student ID"));
        if (s == null) throw new CareerException("No student with that ID.");
        s.displayProfile();
        System.out.println("--- Applications ---");
        Application[] apps = system.getApplicationsForStudent(s.getId());
        printApplications(apps);
        for (Application a : apps) {
            printApplicationHistory(a);
        }
        System.out.println("--- Events ---");
        for (EventRegistration r : system.getRegistrationsForStudent(s.getId())) {
            System.out.println("   " + system.findEvent(r.getEventId()).getTitle() + " - " + r.getStatus());
        }
        System.out.println("--- Mentorship ---");
        MentorshipAssignment[] mine = system.getAssignmentsForStudent(s.getId());
        printAssignments(mine);
        for (MentorshipAssignment a : mine) {
            printSessions(system.getSessionsForAssignment(a.getId()));
        }
    }
}
