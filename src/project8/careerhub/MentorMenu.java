package project8;

import java.time.LocalDate;

public class MentorMenu extends Menu {
    private Mentor mentor;

    public MentorMenu(CareerSystem system, InputHelper input, Mentor mentor) {
        super(system, input);
        this.mentor = mentor;
    }

    @Override
    protected String getTitle() {
        return "Mentor Menu (" + mentor.getName() + ")";
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View my profile",
            "Edit my profile, experience and expertise",
            "View mentorship requests",
            "Accept or decline a request",
            "My mentees",
            "Schedule a mentoring session",
            "Record a session result",
            "Cancel a session",
            "My sessions",
            "End a mentorship"
        };
    }

    @Override
    protected void handleChoice(int choice) throws CareerException {
        switch (choice) {
            case 1:
                mentor.displayProfile();
                System.out.println("Current mentees: " + system.countActiveMentees(mentor.getId()));
                break;
            case 2:
                editProfile();
                break;
            case 3:
                printRequests(system.getRequestsForMentor(mentor.getId()));
                break;
            case 4:
                reviewRequest();
                break;
            case 5:
                printAssignments(system.getAssignmentsForMentor(mentor.getId()));
                break;
            case 6:
                scheduleSession();
                break;
            case 7:
                recordSession();
                break;
            case 8:
                system.cancelSession(mentor, input.readInt("Session ID"));
                System.out.println("Session cancelled.");
                break;
            case 9:
                for (MentorshipAssignment a : system.getAssignmentsForMentor(mentor.getId())) {
                    printSessions(system.getSessionsForAssignment(a.getId()));
                }
                break;
            case 10:
                endMentorship();
                break;
        }
    }

    private void editProfile() {
        System.out.println("Press Enter to keep the current value.");
        mentor.setName(input.readLine("Name", mentor.getName()));
        mentor.setEmail(input.readLine("Email", mentor.getEmail()));
        mentor.setCompany(input.readLine("Company", mentor.getCompany()));
        mentor.setJobTitle(input.readLine("Job title", mentor.getJobTitle()));
        try {
            mentor.setYearsExperience(Integer.parseInt(input.readLine("Years of experience",
                    String.valueOf(mentor.getYearsExperience()))));
        } catch (NumberFormatException e) {
            System.out.println("Years of experience not changed - that was not a number.");
        }
        mentor.setExperience(input.readLine("Professional experience", mentor.getExperience()));
        mentor.setExpertise(FileManager.splitList(input.readLine("Technical expertise, comma separated",
                FileManager.joinList(mentor.getExpertise()))));
        mentor.setCareerAreas(FileManager.splitList(input.readLine("Career areas you can advise on, comma separated",
                FileManager.joinList(mentor.getCareerAreas()))));
        mentor.setMaxMentees(input.readInt("Maximum number of mentees", 1, 10));
        mentor.setAlumni(input.readYesNo("Are you an alumnus of the university?"));
        System.out.println("Profile saved.");
    }

    private void reviewRequest() throws CareerException {
        int requestId = input.readInt("Request ID");
        MentorshipRequest r = system.findRequest(requestId);
        if (r == null || r.getMentorId() != mentor.getId()) {
            throw new CareerException("You don't have a request with ID " + requestId);
        }
        Student s = system.findStudent(r.getStudentId());
        s.displayProfile();
        System.out.println("Their message: " + r.getMessage());
        System.out.println("Match score with you: " + system.calculateMatchScore(s, mentor));

        boolean accept = input.readYesNo("Accept this request?");
        String reply = input.readLine("Reply to the student (optional)");
        system.respondToRequest(mentor, requestId, accept, reply);
        System.out.println(accept ? "Request accepted. " + s.getName() + " is now your mentee." : "Request declined.");
    }

    private void scheduleSession() throws CareerException {
        printAssignments(system.getAssignmentsForMentor(mentor.getId()));
        int assignmentId = input.readInt("Mentorship ID");
        LocalDate date = input.readDate("Date");
        String time = input.readTime("Start time");
        int minutes = input.readInt("Length in minutes", 15, 180);
        String topic = input.readRequired("Topic");
        MentoringSession s = system.scheduleSession(mentor, assignmentId, date, time, minutes, topic);
        System.out.println("Session #" + s.getId() + " scheduled for " + date + " at " + time + ".");
    }

    private void recordSession() throws CareerException {
        int sessionId = input.readInt("Session ID");
        boolean held = input.readYesNo("Did the session take place?");
        String notes = input.readLine("Notes (what you covered, next steps)");
        system.recordSession(mentor, sessionId, held, notes);
        System.out.println("Session recorded.");
    }

    private void endMentorship() throws CareerException {
        int id = input.readInt("Mentorship ID");
        MentorshipAssignment a = system.findAssignment(id);
        if (a == null || a.getMentorId() != mentor.getId()) {
            throw new CareerException("You don't have a mentorship with ID " + id);
        }
        system.endMentorship(id);
        System.out.println("Mentorship marked as completed.");
    }
}
