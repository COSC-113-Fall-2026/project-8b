package project8;

import java.time.LocalDate;

/**
 * Something a student can apply for. Internship and Job extend this class.
 */
public abstract class Opportunity {
    public static final String OPEN = "Open";
    public static final String CLOSED = "Closed";
    public static final String FILLED = "Filled";

    private int id;
    private String title;
    private int employerId;
    private String description;
    private String location;
    private String[] requiredSkills;
    private double minGpa;
    private LocalDate deadline;
    private int openings;
    private String status;

    public Opportunity(int id, String title, int employerId, String description, String location,
                       String[] requiredSkills, double minGpa, LocalDate deadline, int openings, String status) {
        this.id = id;
        this.title = title;
        this.employerId = employerId;
        this.description = description;
        this.location = location;
        this.requiredSkills = requiredSkills;
        this.minGpa = minGpa;
        this.deadline = deadline;
        this.openings = openings;
        this.status = status;
    }

    public abstract String getType();

    // details that only the subclass knows about (pay, duration, etc.)
    public abstract String getExtraDetails();

    public abstract String toFileString();

    // shared part of the file line, subclasses add their own fields after it
    protected String baseFileString() {
        return getType().toUpperCase() + "|" + id + "|" + title + "|" + employerId + "|" + description + "|" + location
                + "|" + FileManager.joinList(requiredSkills) + "|" + minGpa + "|" + deadline + "|" + openings + "|" + status;
    }

    public boolean isOpen() {
        return status.equals(OPEN) && !LocalDate.now().isAfter(deadline);
    }

    public boolean requiresSkill(String skill) {
        return FileManager.containsIgnoreCase(requiredSkills, skill);
    }

    // overloaded: match a keyword against the title/description...
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase();
        return title.toLowerCase().contains(k) || description.toLowerCase().contains(k);
    }

    // ...or a keyword and a required skill together
    public boolean matches(String keyword, String skill) {
        return matches(keyword) && (skill.isEmpty() || requiresSkill(skill));
    }

    public void displayDetails(String employerName) {
        System.out.println(getType() + " #" + id + ": " + title);
        System.out.println("  Employer   : " + employerName);
        System.out.println("  Description: " + description);
        System.out.println("  Location   : " + location);
        System.out.println("  Skills     : " + (requiredSkills.length == 0 ? "-" : String.join(", ", requiredSkills)));
        System.out.println("  Min GPA    : " + (minGpa > 0 ? minGpa : "none"));
        System.out.println("  Deadline   : " + deadline);
        System.out.println("  Openings   : " + openings);
        System.out.println("  Status     : " + status);
        System.out.println("  " + getExtraDetails());
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getEmployerId() { return employerId; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String[] getRequiredSkills() { return requiredSkills; }
    public double getMinGpa() { return minGpa; }
    public LocalDate getDeadline() { return deadline; }
    public int getOpenings() { return openings; }
    public String getStatus() { return status; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setRequiredSkills(String[] requiredSkills) { this.requiredSkills = requiredSkills; }
    public void setMinGpa(double minGpa) { this.minGpa = minGpa; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public void setOpenings(int openings) { this.openings = openings; }
    public void setStatus(String status) { this.status = status; }
}
