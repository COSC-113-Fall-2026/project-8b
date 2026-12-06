package project8;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

/**
 * Reads and writes all the data files.
 * Each record is one line with fields separated by "|". Lists inside a field use commas.
 * Lines starting with # are comments and blank lines are ignored.
 */
public class FileManager {
    private String folder;
    private int skippedRecords = 0;
    private boolean readError = false;

    private static final String[] FILE_NAMES = {
        "staff.txt", "career-profiles.txt", "mentors.txt", "employers.txt", "opportunities.txt",
        "applications.txt", "events.txt", "registrations.txt", "mentorship-programs.txt",
        "mentorship-requests.txt", "mentorship-assignments.txt", "mentoring-sessions.txt"
    };

    public FileManager(String folder) {
        this.folder = folder;
    }

    // ===================== loading =====================

    public void loadAll(CareerSystem system) {
        skippedRecords = 0;
        readError = false;
        // order matters: records that point to other records are loaded after them
        loadStaff(system);
        loadStudents(system);
        loadMentors(system);
        loadEmployers(system);
        loadOpportunities(system);
        loadApplications(system);
        loadEvents(system);
        loadRegistrations(system);
        loadPrograms(system);
        loadRequests(system);
        loadAssignments(system);
        loadSessions(system);
        if (skippedRecords > 0) {
            System.out.println(skippedRecords + " invalid record(s) were skipped (see messages above).");
        }
        // saving would overwrite the files without the skipped records, so keep a copy of the originals first
        if (skippedRecords > 0 || readError) {
            backupFiles();
        }
    }

    private void backupFiles() {
        File backupDir = new File(folder, "backup");
        backupDir.mkdirs();
        for (String name : FILE_NAMES) {
            File original = new File(folder, name);
            if (original.isFile()) {
                try {
                    Files.copy(original.toPath(), new File(backupDir, name).toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    System.out.println("Could not back up " + name + ": " + e.getMessage());
                }
            }
        }
        System.out.println("A copy of the original data files was saved in " + backupDir.getPath()
                + " so the skipped records can be fixed by hand.");
    }

    private void loadStaff(CareerSystem system) {
        String fileName = "staff.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 7);
                int id = Integer.parseInt(f[1]);
                if (f[0].equalsIgnoreCase("ADMIN")) {
                    system.addUser(new Admin(id, f[4], f[5], f[2], f[3]));
                } else if (f[0].equalsIgnoreCase("COORDINATOR")) {
                    system.addUser(new Coordinator(id, f[4], f[5], f[2], f[3], f[6]));
                } else {
                    throw new IllegalArgumentException("role must be ADMIN or COORDINATOR");
                }
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadStudents(CareerSystem system) {
        String fileName = "career-profiles.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 11);
                LocalDate grad = f[7].isEmpty() ? null : LocalDate.parse(f[7]);
                Student s = new Student(Integer.parseInt(f[0]), f[3], f[4], f[1], f[2], f[5],
                        Double.parseDouble(f[6]), splitList(f[8]), splitList(f[9]), f[10], grad);
                system.addUser(s);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadMentors(CareerSystem system) {
        String fileName = "mentors.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 13);
                Mentor m = new Mentor(Integer.parseInt(f[0]), f[3], f[4], f[1], f[2], f[5], f[6],
                        Integer.parseInt(f[7]), f[8], splitList(f[9]), splitList(f[10]),
                        Integer.parseInt(f[11]), Boolean.parseBoolean(f[12]));
                system.addUser(m);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadEmployers(CareerSystem system) {
        String fileName = "employers.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 6);
                system.addEmployer(new Employer(Integer.parseInt(f[0]), f[1], f[2], f[3], f[4], f[5]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadOpportunities(CareerSystem system) {
        String fileName = "opportunities.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 13);
                int id = Integer.parseInt(f[1]);
                int employerId = Integer.parseInt(f[3]);
                String[] skills = splitList(f[6]);
                double minGpa = Double.parseDouble(f[7]);
                LocalDate deadline = LocalDate.parse(f[8]);
                int openings = Integer.parseInt(f[9]);
                String status = checkOneOf(f[10], Opportunity.OPEN, Opportunity.CLOSED, Opportunity.FILLED);

                Opportunity o;
                if (f[0].equalsIgnoreCase("INTERNSHIP")) {
                    o = new Internship(id, f[2], employerId, f[4], f[5], skills, minGpa, deadline, openings, status,
                            f[11], Double.parseDouble(f[12]));
                } else if (f[0].equalsIgnoreCase("JOB")) {
                    o = new Job(id, f[2], employerId, f[4], f[5], skills, minGpa, deadline, openings, status,
                            f[11], Double.parseDouble(f[12]));
                } else {
                    throw new IllegalArgumentException("type must be INTERNSHIP or JOB");
                }
                system.addOpportunity(o);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadApplications(CareerSystem system) {
        String fileName = "applications.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 6);
                String status = checkOneOf(f[4], Application.SUBMITTED, Application.UNDER_REVIEW, Application.INTERVIEW,
                        Application.OFFER, Application.ACCEPTED, Application.REJECTED, Application.WITHDRAWN);
                system.addApplication(new Application(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), LocalDate.parse(f[3]), status, f[5]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadEvents(CareerSystem system) {
        String fileName = "events.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = lines[i].split("\\|", -1);
                CareerEvent e;
                if (f[0].trim().equalsIgnoreCase("FAIR")) {
                    f = splitLine(lines[i], 10);
                    e = new CareerFair(Integer.parseInt(f[1]), f[2], LocalDate.parse(f[3]), checkTime(f[4]), f[5],
                            Integer.parseInt(f[6]), checkEventStatus(f[7]), f[8], parseIdList(f[9]));
                } else if (f[0].trim().equalsIgnoreCase("WORKSHOP")) {
                    f = splitLine(lines[i], 11);
                    e = new Workshop(Integer.parseInt(f[1]), f[2], LocalDate.parse(f[3]), checkTime(f[4]), f[5],
                            Integer.parseInt(f[6]), checkEventStatus(f[7]), f[8], f[9], f[10]);
                } else {
                    throw new IllegalArgumentException("type must be FAIR or WORKSHOP");
                }
                system.addEvent(e);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadRegistrations(CareerSystem system) {
        String fileName = "registrations.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 5);
                String status = checkOneOf(f[4], EventRegistration.REGISTERED, EventRegistration.CANCELLED,
                        EventRegistration.ATTENDED, EventRegistration.NO_SHOW);
                EventRegistration r = new EventRegistration(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), LocalDate.parse(f[3]), status);
                // the duplicate-registration rule also applies to the file
                if (r.isActive() && system.findRegistration(r.getEventId(), r.getStudentId()) != null) {
                    throw new IllegalArgumentException("student " + r.getStudentId() + " is already registered for event " + r.getEventId());
                }
                system.addRegistration(r);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadPrograms(CareerSystem system) {
        String fileName = "mentorship-programs.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 7);
                system.addProgram(new MentorshipProgram(Integer.parseInt(f[0]), f[1], f[2], LocalDate.parse(f[3]),
                        LocalDate.parse(f[4]), Integer.parseInt(f[5]), Boolean.parseBoolean(f[6])));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadRequests(CareerSystem system) {
        String fileName = "mentorship-requests.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 8);
                String status = checkOneOf(f[6], MentorshipRequest.PENDING, MentorshipRequest.ACCEPTED, MentorshipRequest.DECLINED);
                system.addRequest(new MentorshipRequest(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), Integer.parseInt(f[3]), LocalDate.parse(f[4]), f[5], status, f[7]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadAssignments(CareerSystem system) {
        String fileName = "mentorship-assignments.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 7);
                String status = checkOneOf(f[5], MentorshipAssignment.ACTIVE, MentorshipAssignment.COMPLETED);
                system.addAssignment(new MentorshipAssignment(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), Integer.parseInt(f[3]), LocalDate.parse(f[4]), status, Integer.parseInt(f[6])));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadSessions(CareerSystem system) {
        String fileName = "mentoring-sessions.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 8);
                String status = checkOneOf(f[6], MentoringSession.SCHEDULED, MentoringSession.COMPLETED,
                        MentoringSession.CANCELLED, MentoringSession.MISSED);
                system.addSession(new MentoringSession(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        LocalDate.parse(f[2]), checkTime(f[3]), Integer.parseInt(f[4]), f[5], status, f[7]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    // reads every line of a file into an array; a missing file just gives an empty array
    private String[] readLines(String fileName) {
        File file = new File(folder, fileName);
        if (!file.exists()) {
            System.out.println("Note: " + file.getPath() + " not found. Starting with no records from it.");
            return new String[0];
        }
        String[] lines = new String[50];
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (count == lines.length) {
                    lines = Arrays.copyOf(lines, lines.length * 2);
                }
                lines[count++] = line;
            }
        } catch (IOException e) {
            readError = true;
            System.out.println("Error reading " + fileName + ": " + e.getMessage() + ". Records after line " + count + " were not loaded.");
        }
        return Arrays.copyOf(lines, count);
    }

    private boolean isSkippable(String line) {
        return line.trim().isEmpty() || line.trim().startsWith("#");
    }

    // splits a line on "|" and makes sure it has the right number of fields
    private String[] splitLine(String line, int expectedFields) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != expectedFields) {
            throw new IllegalArgumentException("expected " + expectedFields + " fields but found " + fields.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    private void reportBadLine(String fileName, int lineNumber, Exception e) {
        String reason;
        if (e instanceof NumberFormatException) {
            reason = "a number field is not a valid number";
        } else if (e instanceof DateTimeParseException) {
            reason = "a date is not valid (use yyyy-mm-dd)";
        } else {
            reason = e.getMessage();
        }
        System.out.println("Warning: " + fileName + " line " + lineNumber + " skipped - " + reason);
        skippedRecords++;
    }

    private String checkOneOf(String value, String... allowed) {
        for (String a : allowed) {
            if (a.equalsIgnoreCase(value)) return a;
        }
        throw new IllegalArgumentException("'" + value + "' is not a valid status");
    }

    private String checkEventStatus(String value) {
        return checkOneOf(value, CareerEvent.SCHEDULED, CareerEvent.COMPLETED, CareerEvent.CANCELLED);
    }

    private String checkTime(String value) {
        if (!value.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException("time '" + value + "' is not valid (use hh:mm)");
        }
        return value;
    }

    private int[] parseIdList(String text) {
        String[] parts = splitList(text);
        int[] ids = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            ids[i] = Integer.parseInt(parts[i]);
        }
        return ids;
    }

    // ===================== saving =====================

    // returns false if any file could not be written
    public boolean saveAll(CareerSystem system) {
        Person[] users = system.getUsers();
        String[] staff = new String[users.length];
        String[] students = new String[users.length];
        String[] mentors = new String[users.length];
        int staffCount = 0, studentCount = 0, mentorCount = 0;
        for (Person p : users) {
            // toFileString() is overridden, so each type writes its own format
            if (p instanceof Student) {
                students[studentCount++] = p.toFileString();
            } else if (p instanceof Mentor) {
                mentors[mentorCount++] = p.toFileString();
            } else {
                staff[staffCount++] = p.toFileString();
            }
        }

        boolean ok = true;
        ok &= writeLines("staff.txt", "# role|id|username|password|name|email|department",
                Arrays.copyOf(staff, staffCount));
        ok &= writeLines("career-profiles.txt", "# id|username|password|name|email|major|gpa|graduationDate|skills|interests|resume",
                Arrays.copyOf(students, studentCount));
        ok &= writeLines("mentors.txt", "# id|username|password|name|email|company|jobTitle|years|experience|expertise|careerAreas|maxMentees|alumni",
                Arrays.copyOf(mentors, mentorCount));

        Employer[] employers = system.getEmployers();
        String[] lines = new String[employers.length];
        for (int i = 0; i < employers.length; i++) lines[i] = employers[i].toFileString();
        ok &= writeLines("employers.txt", "# id|name|industry|location|contactName|contactEmail", lines);

        Opportunity[] opportunities = system.getOpportunities();
        lines = new String[opportunities.length];
        for (int i = 0; i < opportunities.length; i++) lines[i] = opportunities[i].toFileString();
        ok &= writeLines("opportunities.txt", "# type|id|title|employerId|description|location|skills|minGpa|deadline|openings|status|"
                + "duration or jobType|hourlyPay or salary", lines);

        Application[] applications = system.getApplications();
        lines = new String[applications.length];
        for (int i = 0; i < applications.length; i++) lines[i] = applications[i].toFileString();
        ok &= writeLines("applications.txt", "# id|studentId|opportunityId|dateApplied|status|history", lines);

        CareerEvent[] events = system.getEvents();
        lines = new String[events.length];
        for (int i = 0; i < events.length; i++) lines[i] = events[i].toFileString();
        ok &= writeLines("events.txt", "# FAIR|id|title|date|time|location|capacity|status|description|employerIds\n"
                + "# WORKSHOP|id|title|date|time|location|capacity|status|description|presenter|topic", lines);

        EventRegistration[] registrations = system.getRegistrations();
        lines = new String[registrations.length];
        for (int i = 0; i < registrations.length; i++) lines[i] = registrations[i].toFileString();
        ok &= writeLines("registrations.txt", "# id|eventId|studentId|dateRegistered|status", lines);

        MentorshipProgram[] programs = system.getPrograms();
        lines = new String[programs.length];
        for (int i = 0; i < programs.length; i++) lines[i] = programs[i].toFileString();
        ok &= writeLines("mentorship-programs.txt", "# id|name|description|startDate|endDate|maxStudents|active", lines);

        MentorshipRequest[] requests = system.getRequests();
        lines = new String[requests.length];
        for (int i = 0; i < requests.length; i++) lines[i] = requests[i].toFileString();
        ok &= writeLines("mentorship-requests.txt", "# id|studentId|mentorId|programId|date|message|status|response", lines);

        MentorshipAssignment[] assignments = system.getAssignments();
        lines = new String[assignments.length];
        for (int i = 0; i < assignments.length; i++) lines[i] = assignments[i].toFileString();
        ok &= writeLines("mentorship-assignments.txt", "# id|studentId|mentorId|programId|startDate|status|matchScore", lines);

        MentoringSession[] sessions = system.getSessions();
        lines = new String[sessions.length];
        for (int i = 0; i < sessions.length; i++) lines[i] = sessions[i].toFileString();
        ok &= writeLines("mentoring-sessions.txt", "# id|assignmentId|date|time|minutes|topic|status|notes", lines);

        return ok;
    }

    // writes to a temporary file first, so the old file is not lost if something goes wrong
    private boolean writeLines(String fileName, String header, String[] lines) {
        File dir = new File(folder);
        File target = new File(dir, fileName);
        File temp = new File(dir, fileName + ".tmp");
        try {
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("could not create folder " + dir.getPath());
            }
            try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
                out.println(header);
                for (String line : lines) {
                    out.println(line);
                }
                if (out.checkError()) {
                    throw new IOException("write failed");
                }
            }
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.out.println("Error: could not save " + fileName + " (" + e.getMessage() + "). Your latest changes may not be saved.");
            temp.delete();
            return false;
        }
    }

    // ===================== small helpers for comma lists =====================

    public static String joinList(String[] items) {
        return String.join(",", items);
    }

    public static String[] splitList(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = text.split(",");
        String[] result = new String[parts.length];
        int n = 0;
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                result[n++] = part.trim();
            }
        }
        return Arrays.copyOf(result, n);
    }

    public static boolean containsIgnoreCase(String[] list, String value) {
        for (String item : list) {
            if (item.equalsIgnoreCase(value.trim())) return true;
        }
        return false;
    }
}
