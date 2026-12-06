package project8;

import java.time.LocalDate;

/**
 * One meeting between a mentor and their mentee.
 */
public class MentoringSession {
    public static final String SCHEDULED = "Scheduled";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";
    public static final String MISSED = "Missed";

    private int id;
    private int assignmentId;
    private LocalDate date;
    private String time;
    private int minutes;
    private String topic;
    private String status;
    private String notes;

    public MentoringSession(int id, int assignmentId, LocalDate date, String time, int minutes, String topic) {
        this(id, assignmentId, date, time, minutes, topic, SCHEDULED, "");
    }

    public MentoringSession(int id, int assignmentId, LocalDate date, String time, int minutes,
                            String topic, String status, String notes) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.date = date;
        this.time = time;
        this.minutes = minutes;
        this.topic = topic;
        this.status = status;
        this.notes = notes;
    }

    public String toFileString() {
        return id + "|" + assignmentId + "|" + date + "|" + time + "|" + minutes + "|" + topic + "|" + status + "|" + notes;
    }

    public int getId() { return id; }
    public int getAssignmentId() { return assignmentId; }
    public LocalDate getDate() { return date; }
    public String getTime() { return time; }
    public int getMinutes() { return minutes; }
    public String getTopic() { return topic; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
}
