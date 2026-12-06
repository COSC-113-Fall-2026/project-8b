package project8;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Holds all the records in arrays of objects and contains the business rules.
 * The menus call these methods; FileManager fills the arrays at startup and saves them.
 */
public class CareerSystem {
    private Person[] users = new Person[10];
    private int userCount = 0;
    private Employer[] employers = new Employer[10];
    private int employerCount = 0;
    private Opportunity[] opportunities = new Opportunity[10];
    private int opportunityCount = 0;
    private Application[] applications = new Application[10];
    private int applicationCount = 0;
    private CareerEvent[] events = new CareerEvent[10];
    private int eventCount = 0;
    private EventRegistration[] registrations = new EventRegistration[10];
    private int registrationCount = 0;
    private MentorshipProgram[] programs = new MentorshipProgram[10];
    private int programCount = 0;
    private MentorshipRequest[] requests = new MentorshipRequest[10];
    private int requestCount = 0;
    private MentorshipAssignment[] assignments = new MentorshipAssignment[10];
    private int assignmentCount = 0;
    private MentoringSession[] sessions = new MentoringSession[10];
    private int sessionCount = 0;

    private FileManager fileManager;

    public CareerSystem(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public void loadData() {
        fileManager.loadAll(this);
        // without any users nobody could log in, so make a default admin
        if (userCount == 0) {
            users[userCount++] = new Admin(1, "Default Admin", "admin@university.edu", "admin", "admin123");
            System.out.println("No user accounts found. Created default admin (username: admin, password: admin123).");
            saveData();
        }
    }

    public boolean saveData() {
        return fileManager.saveAll(this);
    }

    // doubles the size of an array when it is full
    private static <T> T[] grow(T[] array) {
        return Arrays.copyOf(array, array.length * 2);
    }

    // ===================== adding records (used by loading and by the menus) =====================

    public void addUser(Person p) throws CareerException {
        if (findUser(p.getId()) != null) {
            throw new CareerException("duplicate user ID " + p.getId());
        }
        if (findUser(p.getUsername()) != null) {
            throw new CareerException("username '" + p.getUsername() + "' is already used");
        }
        if (userCount == users.length) users = grow(users);
        users[userCount++] = p;
    }

    public void addEmployer(Employer e) throws CareerException {
        if (findEmployer(e.getId()) != null) {
            throw new CareerException("duplicate employer ID " + e.getId());
        }
        if (employerCount == employers.length) employers = grow(employers);
        employers[employerCount++] = e;
    }

    public void addOpportunity(Opportunity o) throws CareerException {
        if (findOpportunity(o.getId()) != null) {
            throw new CareerException("duplicate opportunity ID " + o.getId());
        }
        if (findEmployer(o.getEmployerId()) == null) {
            throw new CareerException("employer ID " + o.getEmployerId() + " does not exist");
        }
        if (opportunityCount == opportunities.length) opportunities = grow(opportunities);
        opportunities[opportunityCount++] = o;
    }

    public void addApplication(Application a) throws CareerException {
        if (findApplication(a.getId()) != null) {
            throw new CareerException("duplicate application ID " + a.getId());
        }
        if (findStudent(a.getStudentId()) == null || findOpportunity(a.getOpportunityId()) == null) {
            throw new CareerException("application refers to a student or posting that does not exist");
        }
        if (applicationCount == applications.length) applications = grow(applications);
        applications[applicationCount++] = a;
    }

    public void addEvent(CareerEvent e) throws CareerException {
        if (findEvent(e.getId()) != null) {
            throw new CareerException("duplicate event ID " + e.getId());
        }
        if (eventCount == events.length) events = grow(events);
        events[eventCount++] = e;
    }

    public void addRegistration(EventRegistration r) throws CareerException {
        if (findRegistrationById(r.getId()) != null) {
            throw new CareerException("duplicate registration ID " + r.getId());
        }
        if (findEvent(r.getEventId()) == null || findStudent(r.getStudentId()) == null) {
            throw new CareerException("registration refers to an event or student that does not exist");
        }
        if (registrationCount == registrations.length) registrations = grow(registrations);
        registrations[registrationCount++] = r;
    }

    public void addProgram(MentorshipProgram p) throws CareerException {
        if (findProgram(p.getId()) != null) {
            throw new CareerException("duplicate program ID " + p.getId());
        }
        if (programCount == programs.length) programs = grow(programs);
        programs[programCount++] = p;
    }

    public void addRequest(MentorshipRequest r) throws CareerException {
        if (findRequest(r.getId()) != null) {
            throw new CareerException("duplicate request ID " + r.getId());
        }
        if (findStudent(r.getStudentId()) == null || findMentor(r.getMentorId()) == null) {
            throw new CareerException("request refers to a student or mentor that does not exist");
        }
        if (requestCount == requests.length) requests = grow(requests);
        requests[requestCount++] = r;
    }

    public void addAssignment(MentorshipAssignment a) throws CareerException {
        if (findAssignment(a.getId()) != null) {
            throw new CareerException("duplicate assignment ID " + a.getId());
        }
        if (findStudent(a.getStudentId()) == null || findMentor(a.getMentorId()) == null) {
            throw new CareerException("assignment refers to a student or mentor that does not exist");
        }
        if (assignmentCount == assignments.length) assignments = grow(assignments);
        assignments[assignmentCount++] = a;
    }

    public void addSession(MentoringSession s) throws CareerException {
        if (findSession(s.getId()) != null) {
            throw new CareerException("duplicate session ID " + s.getId());
        }
        if (findAssignment(s.getAssignmentId()) == null) {
            throw new CareerException("session refers to assignment " + s.getAssignmentId() + " which does not exist");
        }
        if (sessionCount == sessions.length) sessions = grow(sessions);
        sessions[sessionCount++] = s;
    }

    // ===================== finding records =====================

    // overloaded: find by ID...
    public Person findUser(int id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getId() == id) return users[i];
        }
        return null;
    }

    // ...or by username (not case sensitive)
    public Person findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username)) return users[i];
        }
        return null;
    }

    public Student findStudent(int id) {
        Person p = findUser(id);
        return (p instanceof Student) ? (Student) p : null;
    }

    public Mentor findMentor(int id) {
        Person p = findUser(id);
        return (p instanceof Mentor) ? (Mentor) p : null;
    }

    public Employer findEmployer(int id) {
        for (int i = 0; i < employerCount; i++) {
            if (employers[i].getId() == id) return employers[i];
        }
        return null;
    }

    public Opportunity findOpportunity(int id) {
        for (int i = 0; i < opportunityCount; i++) {
            if (opportunities[i].getId() == id) return opportunities[i];
        }
        return null;
    }

    public Application findApplication(int id) {
        for (int i = 0; i < applicationCount; i++) {
            if (applications[i].getId() == id) return applications[i];
        }
        return null;
    }

    public CareerEvent findEvent(int id) {
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getId() == id) return events[i];
        }
        return null;
    }

    public EventRegistration findRegistrationById(int id) {
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getId() == id) return registrations[i];
        }
        return null;
    }

    // the student's current (not cancelled) registration for an event, or null
    public EventRegistration findRegistration(int eventId, int studentId) {
        for (int i = 0; i < registrationCount; i++) {
            EventRegistration r = registrations[i];
            if (r.getEventId() == eventId && r.getStudentId() == studentId && r.isActive()) return r;
        }
        return null;
    }

    public MentorshipProgram findProgram(int id) {
        for (int i = 0; i < programCount; i++) {
            if (programs[i].getId() == id) return programs[i];
        }
        return null;
    }

    public MentorshipRequest findRequest(int id) {
        for (int i = 0; i < requestCount; i++) {
            if (requests[i].getId() == id) return requests[i];
        }
        return null;
    }

    public MentorshipAssignment findAssignment(int id) {
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getId() == id) return assignments[i];
        }
        return null;
    }

    public MentoringSession findSession(int id) {
        for (int i = 0; i < sessionCount; i++) {
            if (sessions[i].getId() == id) return sessions[i];
        }
        return null;
    }

    public String getEmployerName(int employerId) {
        Employer e = findEmployer(employerId);
        return e == null ? "Unknown" : e.getName();
    }

    public String getUserName(int userId) {
        Person p = findUser(userId);
        return p == null ? "Unknown" : p.getName();
    }

    // ===================== accounts =====================

    public Person login(String username, String password) {
        Person p = findUser(username);
        if (p != null && p.checkPassword(password)) {
            return p;
        }
        return null;
    }

    public Student registerStudent(String name, String email, String username, String password) throws CareerException {
        checkNewAccount(name, email, username, password);
        Student s = new Student(nextUserId("Student", 1001), name, email, username, password);
        addUser(s);
        return s;
    }

    public Mentor registerMentor(String name, String email, String username, String password) throws CareerException {
        checkNewAccount(name, email, username, password);
        Mentor m = new Mentor(nextUserId("Mentor", 2001), name, email, username, password);
        addUser(m);
        return m;
    }

    public Coordinator addCoordinator(String name, String email, String username, String password, String department)
            throws CareerException {
        checkNewAccount(name, email, username, password);
        Coordinator c = new Coordinator(nextStaffId(), name, email, username, password, department);
        addUser(c);
        return c;
    }

    public Admin addAdmin(String name, String email, String username, String password) throws CareerException {
        checkNewAccount(name, email, username, password);
        Admin a = new Admin(nextStaffId(), name, email, username, password);
        addUser(a);
        return a;
    }

    public void resetPassword(int userId, String newPassword) throws CareerException {
        Person p = findUser(userId);
        if (p == null) throw new CareerException("No user with ID " + userId);
        if (newPassword.length() < 6) throw new CareerException("Password must be at least 6 characters.");
        p.setPassword(newPassword);
    }

    private void checkNewAccount(String name, String email, String username, String password) throws CareerException {
        if (name.trim().isEmpty()) throw new CareerException("Name is required.");
        if (!email.contains("@") || !email.contains(".")) throw new CareerException("Email address is not valid.");
        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new CareerException("Username must be 3-20 letters, numbers or underscores.");
        }
        if (findUser(username) != null) throw new CareerException("That username is already taken.");
        if (password.length() < 6) throw new CareerException("Password must be at least 6 characters.");
    }

    // students get IDs from 1001, mentors from 2001
    private int nextUserId(String role, int firstId) {
        int next = firstId;
        for (int i = 0; i < userCount; i++) {
            if (users[i].getRole().equals(role) && users[i].getId() >= next) next = users[i].getId() + 1;
        }
        return next;
    }

    // admins and coordinators share IDs 1-999
    private int nextStaffId() {
        int next = 1;
        for (int i = 0; i < userCount; i++) {
            if ((users[i] instanceof Admin || users[i] instanceof Coordinator) && users[i].getId() >= next) {
                next = users[i].getId() + 1;
            }
        }
        return next;
    }

    // ===================== next IDs for new records =====================

    public int nextEmployerId() {
        int next = 1;
        for (int i = 0; i < employerCount; i++) next = Math.max(next, employers[i].getId() + 1);
        return next;
    }

    public int nextOpportunityId() {
        int next = 1;
        for (int i = 0; i < opportunityCount; i++) next = Math.max(next, opportunities[i].getId() + 1);
        return next;
    }

    public int nextEventId() {
        int next = 1;
        for (int i = 0; i < eventCount; i++) next = Math.max(next, events[i].getId() + 1);
        return next;
    }

    public int nextProgramId() {
        int next = 1;
        for (int i = 0; i < programCount; i++) next = Math.max(next, programs[i].getId() + 1);
        return next;
    }

    private int nextApplicationId() {
        int next = 1;
        for (int i = 0; i < applicationCount; i++) next = Math.max(next, applications[i].getId() + 1);
        return next;
    }

    private int nextRegistrationId() {
        int next = 1;
        for (int i = 0; i < registrationCount; i++) next = Math.max(next, registrations[i].getId() + 1);
        return next;
    }

    private int nextRequestId() {
        int next = 1;
        for (int i = 0; i < requestCount; i++) next = Math.max(next, requests[i].getId() + 1);
        return next;
    }

    private int nextAssignmentId() {
        int next = 1;
        for (int i = 0; i < assignmentCount; i++) next = Math.max(next, assignments[i].getId() + 1);
        return next;
    }

    private int nextSessionId() {
        int next = 1;
        for (int i = 0; i < sessionCount; i++) next = Math.max(next, sessions[i].getId() + 1);
        return next;
    }

    // ===================== internships and jobs =====================

    // overloaded search methods - the shorter ones just fill in "any" for the missing filters
    public Opportunity[] searchOpportunities(String keyword) {
        return searchOpportunities(keyword, "", "");
    }

    public Opportunity[] searchOpportunities(String keyword, String type) {
        return searchOpportunities(keyword, type, "");
    }

    public Opportunity[] searchOpportunities(String keyword, String type, String skill) {
        Opportunity[] results = new Opportunity[opportunityCount];
        int found = 0;
        for (int i = 0; i < opportunityCount; i++) {
            Opportunity o = opportunities[i];
            if (!o.isOpen()) continue;
            if (!type.isEmpty() && !o.getType().equalsIgnoreCase(type)) continue;
            if (o.matches(keyword, skill)) {
                results[found++] = o;
            }
        }
        return Arrays.copyOf(results, found);
    }

    public Application applyForOpportunity(Student s, int opportunityId) throws CareerException {
        Opportunity o = findOpportunity(opportunityId);
        if (o == null) throw new CareerException("No posting with ID " + opportunityId);
        if (!s.isProfileComplete()) {
            throw new CareerException("Please complete your profile (major, GPA, graduation date, skills, interests) before applying.");
        }
        if (!o.isOpen()) throw new CareerException("This posting is closed or past its deadline.");
        if (s.getGpa() < o.getMinGpa()) {
            throw new CareerException("This posting needs a GPA of at least " + o.getMinGpa() + ".");
        }
        for (int i = 0; i < applicationCount; i++) {
            Application a = applications[i];
            if (a.getStudentId() == s.getId() && a.getOpportunityId() == opportunityId
                    && !a.getStatus().equals(Application.WITHDRAWN)) {
                throw new CareerException("You already applied for this posting (application #" + a.getId() + ").");
            }
        }
        Application app = new Application(nextApplicationId(), s.getId(), opportunityId);
        addApplication(app);
        return app;
    }

    public void withdrawApplication(Student s, int applicationId) throws CareerException {
        Application a = findApplication(applicationId);
        if (a == null || a.getStudentId() != s.getId()) {
            throw new CareerException("You don't have an application with ID " + applicationId);
        }
        if (a.isFinished()) throw new CareerException("This application is already " + a.getStatus() + ".");
        a.changeStatus(Application.WITHDRAWN);
    }

    public void updateApplicationStatus(int applicationId, String newStatus) throws CareerException {
        Application a = findApplication(applicationId);
        if (a == null) throw new CareerException("No application with ID " + applicationId);
        if (a.isFinished()) throw new CareerException("This application is already " + a.getStatus() + " and can't be changed.");
        if (a.getStatus().equals(newStatus)) throw new CareerException("The application is already " + newStatus + ".");
        a.changeStatus(newStatus);

        // when all openings have been accepted the posting is marked as filled
        if (newStatus.equals(Application.ACCEPTED)) {
            Opportunity o = findOpportunity(a.getOpportunityId());
            int accepted = 0;
            for (int i = 0; i < applicationCount; i++) {
                if (applications[i].getOpportunityId() == o.getId() && applications[i].getStatus().equals(Application.ACCEPTED)) {
                    accepted++;
                }
            }
            if (accepted >= o.getOpenings()) o.setStatus(Opportunity.FILLED);
        }
    }

    public Application[] getApplicationsForStudent(int studentId) {
        Application[] result = new Application[applicationCount];
        int n = 0;
        for (int i = 0; i < applicationCount; i++) {
            if (applications[i].getStudentId() == studentId) result[n++] = applications[i];
        }
        return Arrays.copyOf(result, n);
    }

    public Application[] getApplicationsForOpportunity(int opportunityId) {
        Application[] result = new Application[applicationCount];
        int n = 0;
        for (int i = 0; i < applicationCount; i++) {
            if (applications[i].getOpportunityId() == opportunityId) result[n++] = applications[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== career events =====================

    // number of seats taken (cancelled registrations don't count)
    public int countRegistrations(int eventId) {
        int count = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getEventId() == eventId && registrations[i].isActive()) count++;
        }
        return count;
    }

    public EventRegistration registerForEvent(Student s, int eventId) throws CareerException {
        CareerEvent e = findEvent(eventId);
        if (e == null) throw new CareerException("No event with ID " + eventId);
        if (!e.isOpenForRegistration()) throw new CareerException("Registration is closed for this event.");

        // rule: no duplicate registrations
        if (findRegistration(eventId, s.getId()) != null) {
            throw new CareerException("You are already registered for \"" + e.getTitle() + "\".");
        }
        // rule: capacity limit
        if (countRegistrations(eventId) >= e.getCapacity()) {
            throw new CareerException("Sorry, \"" + e.getTitle() + "\" is full (capacity " + e.getCapacity() + ").");
        }
        EventRegistration r = new EventRegistration(nextRegistrationId(), eventId, s.getId());
        addRegistration(r);
        return r;
    }

    public void cancelRegistration(Student s, int eventId) throws CareerException {
        EventRegistration r = findRegistration(eventId, s.getId());
        if (r == null) throw new CareerException("You are not registered for event " + eventId);
        if (!findEvent(eventId).isOpenForRegistration()) {
            throw new CareerException("This event has already taken place or was closed.");
        }
        r.setStatus(EventRegistration.CANCELLED);
    }

    public void markAttendance(int eventId, int studentId, boolean attended) throws CareerException {
        EventRegistration r = findRegistration(eventId, studentId);
        if (r == null) throw new CareerException("That student is not registered for this event.");
        if (findEvent(eventId).getDate().isAfter(LocalDate.now())) {
            throw new CareerException("Attendance can only be recorded on or after the event date.");
        }
        r.setStatus(attended ? EventRegistration.ATTENDED : EventRegistration.NO_SHOW);
    }

    public void completeEvent(int eventId) throws CareerException {
        CareerEvent e = findEvent(eventId);
        if (e == null) throw new CareerException("No event with ID " + eventId);
        if (!e.getStatus().equals(CareerEvent.SCHEDULED)) throw new CareerException("Event is already " + e.getStatus());
        if (e.getDate().isAfter(LocalDate.now())) throw new CareerException("The event hasn't happened yet.");
        e.setStatus(CareerEvent.COMPLETED);
        // anyone still just "Registered" didn't have attendance taken, so count them as no-shows
        for (int i = 0; i < registrationCount; i++) {
            EventRegistration r = registrations[i];
            if (r.getEventId() == eventId && r.getStatus().equals(EventRegistration.REGISTERED)) {
                r.setStatus(EventRegistration.NO_SHOW);
            }
        }
    }

    public void cancelEvent(int eventId) throws CareerException {
        CareerEvent e = findEvent(eventId);
        if (e == null) throw new CareerException("No event with ID " + eventId);
        if (!e.getStatus().equals(CareerEvent.SCHEDULED)) throw new CareerException("Event is already " + e.getStatus());
        e.setStatus(CareerEvent.CANCELLED);
    }

    public void changeCapacity(int eventId, int newCapacity) throws CareerException {
        CareerEvent e = findEvent(eventId);
        if (e == null) throw new CareerException("No event with ID " + eventId);
        int taken = countRegistrations(eventId);
        if (newCapacity < taken) {
            throw new CareerException(taken + " students are already registered, capacity can't be lower than that.");
        }
        e.setCapacity(newCapacity);
    }

    public CareerEvent[] getUpcomingEvents() {
        CareerEvent[] result = new CareerEvent[eventCount];
        int n = 0;
        for (int i = 0; i < eventCount; i++) {
            if (events[i].isOpenForRegistration()) result[n++] = events[i];
        }
        return Arrays.copyOf(result, n);
    }

    public EventRegistration[] getRegistrationsForEvent(int eventId) {
        EventRegistration[] result = new EventRegistration[registrationCount];
        int n = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getEventId() == eventId) result[n++] = registrations[i];
        }
        return Arrays.copyOf(result, n);
    }

    public EventRegistration[] getRegistrationsForStudent(int studentId) {
        EventRegistration[] result = new EventRegistration[registrationCount];
        int n = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getStudentId() == studentId) result[n++] = registrations[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== mentorship =====================

    // 15 points for every shared career interest, 10 for every shared technical skill
    public int calculateMatchScore(Student s, Mentor m) {
        int score = 0;
        for (String interest : s.getInterests()) {
            if (FileManager.containsIgnoreCase(m.getCareerAreas(), interest)) score += 15;
        }
        for (String skill : s.getSkills()) {
            if (FileManager.containsIgnoreCase(m.getExpertise(), skill)) score += 10;
        }
        return score;
    }

    public int countActiveMentees(int mentorId) {
        int count = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getMentorId() == mentorId && assignments[i].isActive()) count++;
        }
        return count;
    }

    public boolean isMentorAvailable(Mentor m) {
        return countActiveMentees(m.getId()) < m.getMaxMentees();
    }

    private boolean alreadyPaired(int studentId, int mentorId) {
        for (int i = 0; i < assignmentCount; i++) {
            MentorshipAssignment a = assignments[i];
            if (a.getStudentId() == studentId && a.getMentorId() == mentorId && a.isActive()) return true;
        }
        return false;
    }

    private int countProgramStudents(int programId) {
        int count = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getProgramId() == programId && assignments[i].isActive()) count++;
        }
        return count;
    }

    // available mentors that share at least one interest or skill, best match first
    public Mentor[] findMatchingMentors(Student s) {
        Mentor[] matches = new Mentor[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Mentor) {
                Mentor m = (Mentor) users[i];
                if (calculateMatchScore(s, m) > 0 && isMentorAvailable(m) && !alreadyPaired(s.getId(), m.getId())) {
                    matches[n++] = m;
                }
            }
        }
        // selection sort by score, highest first
        for (int i = 0; i < n - 1; i++) {
            int best = i;
            for (int j = i + 1; j < n; j++) {
                if (calculateMatchScore(s, matches[j]) > calculateMatchScore(s, matches[best])) best = j;
            }
            Mentor temp = matches[i];
            matches[i] = matches[best];
            matches[best] = temp;
        }
        return Arrays.copyOf(matches, n);
    }

    public MentorshipRequest requestMentorship(Student s, int mentorId, int programId, String message) throws CareerException {
        Mentor m = findMentor(mentorId);
        if (m == null) throw new CareerException("No mentor with ID " + mentorId);
        if (programId != 0) {
            MentorshipProgram p = findProgram(programId);
            if (p == null || !p.isActive()) throw new CareerException("That mentorship program is not active.");
        }
        if (alreadyPaired(s.getId(), mentorId)) throw new CareerException(m.getName() + " is already your mentor.");
        for (int i = 0; i < requestCount; i++) {
            MentorshipRequest r = requests[i];
            if (r.getStudentId() == s.getId() && r.getMentorId() == mentorId && r.getStatus().equals(MentorshipRequest.PENDING)) {
                throw new CareerException("You already sent " + m.getName() + " a request that is still pending.");
            }
        }
        MentorshipRequest r = new MentorshipRequest(nextRequestId(), s.getId(), mentorId, programId, message);
        addRequest(r);
        return r;
    }

    public void respondToRequest(Mentor m, int requestId, boolean accept, String response) throws CareerException {
        MentorshipRequest r = findRequest(requestId);
        if (r == null || r.getMentorId() != m.getId()) throw new CareerException("You don't have a request with ID " + requestId);
        if (!r.getStatus().equals(MentorshipRequest.PENDING)) throw new CareerException("That request was already " + r.getStatus());
        if (accept) {
            Student s = findStudent(r.getStudentId());
            createAssignment(s, m, r.getProgramId());
        }
        r.respond(accept, response);
    }

    // used by coordinators to pair a student with a mentor directly
    public MentorshipAssignment assignMentor(int studentId, int mentorId, int programId) throws CareerException {
        Student s = findStudent(studentId);
        Mentor m = findMentor(mentorId);
        if (s == null) throw new CareerException("No student with ID " + studentId);
        if (m == null) throw new CareerException("No mentor with ID " + mentorId);
        if (programId != 0 && findProgram(programId) == null) throw new CareerException("No program with ID " + programId);
        if (alreadyPaired(studentId, mentorId)) throw new CareerException("They are already paired.");
        return createAssignment(s, m, programId);
    }

    private MentorshipAssignment createAssignment(Student s, Mentor m, int programId) throws CareerException {
        if (!isMentorAvailable(m)) {
            throw new CareerException(m.getName() + " already has the maximum of " + m.getMaxMentees() + " mentees.");
        }
        if (programId != 0 && countProgramStudents(programId) >= findProgram(programId).getMaxStudents()) {
            throw new CareerException("That mentorship program is full.");
        }
        MentorshipAssignment a = new MentorshipAssignment(nextAssignmentId(), s.getId(), m.getId(), programId,
                calculateMatchScore(s, m));
        addAssignment(a);
        return a;
    }

    public void endMentorship(int assignmentId) throws CareerException {
        MentorshipAssignment a = findAssignment(assignmentId);
        if (a == null) throw new CareerException("No mentorship with ID " + assignmentId);
        if (!a.isActive()) throw new CareerException("This mentorship has already ended.");
        a.setStatus(MentorshipAssignment.COMPLETED);
        // any sessions still on the calendar are cancelled
        for (int i = 0; i < sessionCount; i++) {
            if (sessions[i].getAssignmentId() == assignmentId && sessions[i].getStatus().equals(MentoringSession.SCHEDULED)) {
                sessions[i].setStatus(MentoringSession.CANCELLED);
            }
        }
    }

    public MentoringSession scheduleSession(Mentor m, int assignmentId, LocalDate date, String time,
                                           int minutes, String topic) throws CareerException {
        MentorshipAssignment a = findAssignment(assignmentId);
        if (a == null || a.getMentorId() != m.getId()) throw new CareerException("You don't have a mentorship with ID " + assignmentId);
        if (!a.isActive()) throw new CareerException("This mentorship has ended.");
        if (date.isBefore(LocalDate.now())) throw new CareerException("The session date can't be in the past.");
        if (minutes < 15 || minutes > 180) throw new CareerException("Sessions must be between 15 and 180 minutes.");

        // the mentor can't have two sessions starting at the same date and time
        for (int i = 0; i < sessionCount; i++) {
            MentoringSession other = sessions[i];
            MentorshipAssignment otherA = findAssignment(other.getAssignmentId());
            if (otherA.getMentorId() == m.getId() && other.getStatus().equals(MentoringSession.SCHEDULED)
                    && other.getDate().equals(date) && other.getTime().equals(time)) {
                throw new CareerException("You already have a session on " + date + " at " + time + ".");
            }
        }
        MentoringSession s = new MentoringSession(nextSessionId(), assignmentId, date, time, minutes, topic);
        addSession(s);
        return s;
    }

    public void recordSession(Mentor m, int sessionId, boolean held, String notes) throws CareerException {
        MentoringSession s = getMentorSession(m, sessionId);
        if (!s.getStatus().equals(MentoringSession.SCHEDULED)) throw new CareerException("Session is already " + s.getStatus());
        if (s.getDate().isAfter(LocalDate.now())) throw new CareerException("This session hasn't happened yet.");
        s.setStatus(held ? MentoringSession.COMPLETED : MentoringSession.MISSED);
        s.setNotes(notes);
    }

    public void cancelSession(Mentor m, int sessionId) throws CareerException {
        MentoringSession s = getMentorSession(m, sessionId);
        if (!s.getStatus().equals(MentoringSession.SCHEDULED)) throw new CareerException("Session is already " + s.getStatus());
        s.setStatus(MentoringSession.CANCELLED);
    }

    private MentoringSession getMentorSession(Mentor m, int sessionId) throws CareerException {
        MentoringSession s = findSession(sessionId);
        if (s == null || findAssignment(s.getAssignmentId()).getMentorId() != m.getId()) {
            throw new CareerException("You don't have a session with ID " + sessionId);
        }
        return s;
    }

    public MentorshipRequest[] getRequestsForMentor(int mentorId) {
        MentorshipRequest[] result = new MentorshipRequest[requestCount];
        int n = 0;
        for (int i = 0; i < requestCount; i++) {
            if (requests[i].getMentorId() == mentorId) result[n++] = requests[i];
        }
        return Arrays.copyOf(result, n);
    }

    public MentorshipRequest[] getRequestsForStudent(int studentId) {
        MentorshipRequest[] result = new MentorshipRequest[requestCount];
        int n = 0;
        for (int i = 0; i < requestCount; i++) {
            if (requests[i].getStudentId() == studentId) result[n++] = requests[i];
        }
        return Arrays.copyOf(result, n);
    }

    public MentorshipAssignment[] getAssignmentsForMentor(int mentorId) {
        MentorshipAssignment[] result = new MentorshipAssignment[assignmentCount];
        int n = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getMentorId() == mentorId) result[n++] = assignments[i];
        }
        return Arrays.copyOf(result, n);
    }

    public MentorshipAssignment[] getAssignmentsForStudent(int studentId) {
        MentorshipAssignment[] result = new MentorshipAssignment[assignmentCount];
        int n = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getStudentId() == studentId) result[n++] = assignments[i];
        }
        return Arrays.copyOf(result, n);
    }

    public MentoringSession[] getSessionsForAssignment(int assignmentId) {
        MentoringSession[] result = new MentoringSession[sessionCount];
        int n = 0;
        for (int i = 0; i < sessionCount; i++) {
            if (sessions[i].getAssignmentId() == assignmentId) result[n++] = sessions[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== full arrays (used for listing and saving) =====================

    public Person[] getUsers() { return Arrays.copyOf(users, userCount); }
    public Employer[] getEmployers() { return Arrays.copyOf(employers, employerCount); }
    public Opportunity[] getOpportunities() { return Arrays.copyOf(opportunities, opportunityCount); }
    public Application[] getApplications() { return Arrays.copyOf(applications, applicationCount); }
    public CareerEvent[] getEvents() { return Arrays.copyOf(events, eventCount); }
    public EventRegistration[] getRegistrations() { return Arrays.copyOf(registrations, registrationCount); }
    public MentorshipProgram[] getPrograms() { return Arrays.copyOf(programs, programCount); }
    public MentorshipRequest[] getRequests() { return Arrays.copyOf(requests, requestCount); }
    public MentorshipAssignment[] getAssignments() { return Arrays.copyOf(assignments, assignmentCount); }
    public MentoringSession[] getSessions() { return Arrays.copyOf(sessions, sessionCount); }

    public Student[] getStudents() {
        Student[] result = new Student[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Student) result[n++] = (Student) users[i];
        }
        return Arrays.copyOf(result, n);
    }

    public Mentor[] getMentors() {
        Mentor[] result = new Mentor[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Mentor) result[n++] = (Mentor) users[i];
        }
        return Arrays.copyOf(result, n);
    }
}
