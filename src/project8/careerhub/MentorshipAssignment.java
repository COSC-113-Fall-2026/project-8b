package project8;

import java.time.LocalDate;

/**
 * Record of a student being paired with a mentor.
 */
public class MentorshipAssignment {
    public static final String ACTIVE = "Active";
    public static final String COMPLETED = "Completed";

    private int id;
    private int studentId;
    private int mentorId;
    private int programId;     // 0 = not part of a program
    private LocalDate startDate;
    private String status;
    private int matchScore;

    public MentorshipAssignment(int id, int studentId, int mentorId, int programId, int matchScore) {
        this(id, studentId, mentorId, programId, LocalDate.now(), ACTIVE, matchScore);
    }

    public MentorshipAssignment(int id, int studentId, int mentorId, int programId,
                                LocalDate startDate, String status, int matchScore) {
        this.id = id;
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.programId = programId;
        this.startDate = startDate;
        this.status = status;
        this.matchScore = matchScore;
    }

    public boolean isActive() {
        return status.equals(ACTIVE);
    }

    public String toFileString() {
        return id + "|" + studentId + "|" + mentorId + "|" + programId + "|" + startDate + "|" + status + "|" + matchScore;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getMentorId() { return mentorId; }
    public int getProgramId() { return programId; }
    public LocalDate getStartDate() { return startDate; }
    public String getStatus() { return status; }
    public int getMatchScore() { return matchScore; }
    public void setStatus(String status) { this.status = status; }
}
