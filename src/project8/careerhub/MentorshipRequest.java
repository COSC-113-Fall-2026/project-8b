package project8;

import java.time.LocalDate;

/**
 * A request from a student asking a mentor to mentor them.
 */
public class MentorshipRequest {
    public static final String PENDING = "Pending";
    public static final String ACCEPTED = "Accepted";
    public static final String DECLINED = "Declined";

    private int id;
    private int studentId;
    private int mentorId;
    private int programId;     // 0 if the request is not part of a program
    private LocalDate dateRequested;
    private String message;
    private String status;
    private String response;

    public MentorshipRequest(int id, int studentId, int mentorId, int programId, String message) {
        this(id, studentId, mentorId, programId, LocalDate.now(), message, PENDING, "");
    }

    public MentorshipRequest(int id, int studentId, int mentorId, int programId, LocalDate dateRequested,
                             String message, String status, String response) {
        this.id = id;
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.programId = programId;
        this.dateRequested = dateRequested;
        this.message = message;
        this.status = status;
        this.response = response;
    }

    public void respond(boolean accepted, String response) {
        this.status = accepted ? ACCEPTED : DECLINED;
        this.response = response;
    }

    public String toFileString() {
        return id + "|" + studentId + "|" + mentorId + "|" + programId + "|" + dateRequested
                + "|" + message + "|" + status + "|" + response;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getMentorId() { return mentorId; }
    public int getProgramId() { return programId; }
    public LocalDate getDateRequested() { return dateRequested; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public String getResponse() { return response; }
}
