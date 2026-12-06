package project8;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class StudentMenu extends Menu {
    private Student student;

    public StudentMenu(CareerSystem system, InputHelper input, Student student) {
        super(system, input);
        this.student = student;
    }

    @Override
    protected String getTitle() {
        return "Student Menu (" + student.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View my profile",
            "Edit my profile",
            "Search internships and jobs",
            "View a posting",
            "Apply for an internship or job",
            "Track my applications",
            "Withdraw an application",
            "View upcoming career events",
            "Register for an event",
            "Cancel an event registration",
            "My event registrations",
            "Find mentors that match me",
            "Request a mentor",
            "My mentorship requests, mentors and sessions"
        };
    }

    @Override
    protected void handleChoice(int choice) throws CareerException {
        switch (choice) {
            case 1:
                student.displayProfile();
                break;
            case 2:
                editProfile();
                break;
            case 3:
                search();
                break;
            case 4:
                viewPosting();
                break;
            case 5:
                apply();
                break;
            case 6:
                trackApplications();
                break;
            case 7:
                system.withdrawApplication(student, input.readInt("Application ID"));
                System.out.println("Application withdrawn.");
                break;
            case 8:
                printEvents(system.getUpcomingEvents());
                break;
            case 9:
                registerForEvent();
                break;
            case 10:
                system.cancelRegistration(student, input.readInt("Event ID"));
                System.out.println("Registration cancelled. Your seat is now free for someone else.");
                break;
            case 11:
                myRegistrations();
                break;
            case 12:
                showMatches();
                break;
            case 13:
                requestMentor();
                break;
            case 14:
                myMentorship();
                break;
        }
    }

    private void editProfile() {
        System.out.println("Press Enter to keep the current value.");
        student.setName(input.readLine("Name", student.getName()));
        student.setEmail(input.readLine("Email", student.getEmail()));
        student.setMajor(input.readLine("Major", student.getMajor()));

        String gpa = input.readLine("GPA (0.0 - 4.0)", String.valueOf(student.getGpa()));
        try {
            student.setGpa(Double.parseDouble(gpa));
        } catch (NumberFormatException e) {
            System.out.println("GPA not changed - that was not a number.");
        } catch (IllegalArgumentException e) {
            System.out.println("GPA not changed - " + e.getMessage());
        }

        String grad = input.readLine("Expected graduation date (yyyy-mm-dd)",
                student.getGraduationDate() == null ? "" : student.getGraduationDate().toString());
        try {
            if (!grad.isEmpty()) student.setGraduationDate(LocalDate.parse(grad));
        } catch (DateTimeParseException e) {
            System.out.println("Graduation date not changed - use the format yyyy-mm-dd.");
        }

        String skills = input.readLine("Technical skills, comma separated", FileManager.joinList(student.getSkills()));
        student.setSkills(FileManager.splitList(skills));
        String interests = input.readLine("Career interests, comma separated", FileManager.joinList(student.getInterests()));
        student.setInterests(FileManager.splitList(interests));
        student.setResume(input.readLine("Resume summary", student.getResume()));

        System.out.println("Profile saved." + (student.isProfileComplete() ? "" : " Your profile is still incomplete."));
    }

    private void search() {
        System.out.println("1. Internships  2. Jobs  3. Both");
        int type = input.readInt("Type", 1, 3);
        String keyword = input.readLine("Keyword (Enter for any)");
        String skill = input.readLine("Required skill (Enter for any)");

        Opportunity[] results;
        if (type == 3) {
            results = system.searchOpportunities(keyword, "", skill);
        } else {
            results = system.searchOpportunities(keyword, type == 1 ? "Internship" : "Job", skill);
        }
        System.out.println(results.length + " open posting(s) found:");
        printOpportunities(results);
    }

    private void viewPosting() {
        Opportunity o = system.findOpportunity(input.readInt("Posting ID"));
        if (o == null) {
            System.out.println("No posting with that ID.");
            return;
        }
        // displayDetails calls getExtraDetails(), which is different for Internship and Job
        o.displayDetails(system.getEmployerName(o.getEmployerId()));
    }

    private void apply() throws CareerException {
        int id = input.readInt("Posting ID");
        Application a = system.applyForOpportunity(student, id);
        System.out.println("Application #" + a.getId() + " submitted.");
    }

    private void trackApplications() {
        Application[] apps = system.getApplicationsForStudent(student.getId());
        printApplications(apps);
        if (apps.length > 0 && input.readYesNo("See the history of one application?")) {
            Application a = system.findApplication(input.readInt("Application ID"));
            if (a == null || a.getStudentId() != student.getId()) {
                System.out.println("You don't have an application with that ID.");
            } else {
                printApplicationHistory(a);
            }
        }
    }

    private void registerForEvent() throws CareerException {
        int eventId = input.readInt("Event ID");
        system.registerForEvent(student, eventId);
        CareerEvent e = system.findEvent(eventId);
        System.out.println("You are registered for \"" + e.getTitle() + "\" on " + e.getDate() + ".");
    }

    private void myRegistrations() {
        EventRegistration[] regs = system.getRegistrationsForStudent(student.getId());
        if (regs.length == 0) {
            System.out.println("You haven't registered for any events.");
            return;
        }
        for (EventRegistration r : regs) {
            CareerEvent e = system.findEvent(r.getEventId());
            System.out.printf("Event #%d  %-38s %s  %s%n", e.getId(), e.getTitle(), e.getDate(), r.getStatus());
        }
    }

    private void showMatches() {
        Mentor[] mentors = system.findMatchingMentors(student);
        if (mentors.length == 0) {
            System.out.println("No available mentors match your interests and skills yet. Try adding more to your profile.");
            return;
        }
        System.out.println("Mentors that match your career interests and skills (best first):");
        for (Mentor m : mentors) {
            System.out.println("Score " + system.calculateMatchScore(student, m) + "  " + m);
        }
    }

    private void requestMentor() throws CareerException {
        int mentorId = input.readInt("Mentor ID");
        Mentor m = system.findMentor(mentorId);
        if (m == null) {
            throw new CareerException("No mentor with ID " + mentorId);
        }
        m.displayProfile();
        MentorshipProgram[] programs = system.getPrograms();
        if (programs.length > 0) {
            System.out.println("Mentorship programs:");
            for (MentorshipProgram p : programs) {
                System.out.println("  " + p);
            }
        }
        int programId = input.readInt("Program ID (0 if not part of a program)");
        String message = input.readRequired("What would you like help with?");
        MentorshipRequest r = system.requestMentorship(student, mentorId, programId, message);
        System.out.println("Request #" + r.getId() + " sent to " + m.getName() + ".");
    }

    private void myMentorship() {
        System.out.println("--- My requests ---");
        printRequests(system.getRequestsForStudent(student.getId()));
        System.out.println("--- My mentors ---");
        MentorshipAssignment[] mine = system.getAssignmentsForStudent(student.getId());
        printAssignments(mine);
        System.out.println("--- My sessions ---");
        for (MentorshipAssignment a : mine) {
            printSessions(system.getSessionsForAssignment(a.getId()));
        }
    }
}
