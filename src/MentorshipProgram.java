package project8;

import java.time.LocalDate;

/**
 * A mentorship program run by Career Services (for example "Women in Tech 2027").
 */
public class MentorshipProgram {
    private int id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private int maxStudents;
    private boolean active;

    public MentorshipProgram(int id, String name, String description, LocalDate startDate,
                             LocalDate endDate, int maxStudents, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.maxStudents = maxStudents;
        this.active = active;
    }

    public String toFileString() {
        return id + "|" + name + "|" + description + "|" + startDate + "|" + endDate + "|" + maxStudents + "|" + active;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-32s %s to %s  max %d  %s", id, name, startDate, endDate, maxStudents,
                active ? "Active" : "Inactive");
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getMaxStudents() { return maxStudents; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
