package project8;

import java.time.LocalDate;

/**
 * Links a student to an event. Kept even after it is cancelled so we have a full participation record.
 */
public class EventRegistration {
    public static final String REGISTERED = "Registered";
    public static final String CANCELLED = "Cancelled";
    public static final String ATTENDED = "Attended";
    public static final String NO_SHOW = "No-show";

    private int id;
    private int eventId;
    private int studentId;
    private LocalDate dateRegistered;
    private String status;

    public EventRegistration(int id, int eventId, int studentId) {
        this(id, eventId, studentId, LocalDate.now(), REGISTERED);
    }

    public EventRegistration(int id, int eventId, int studentId, LocalDate dateRegistered, String status) {
        this.id = id;
        this.eventId = eventId;
        this.studentId = studentId;
        this.dateRegistered = dateRegistered;
        this.status = status;
    }

    // a cancelled registration does not take up a seat
    public boolean isActive() {
        return !status.equals(CANCELLED);
    }

    public String toFileString() {
        return id + "|" + eventId + "|" + studentId + "|" + dateRegistered + "|" + status;
    }

    public int getId() { return id; }
    public int getEventId() { return eventId; }
    public int getStudentId() { return studentId; }
    public LocalDate getDateRegistered() { return dateRegistered; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
