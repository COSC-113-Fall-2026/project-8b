package project8;

import java.time.LocalDate;

/**
 * A student's application for an internship or job.
 * The history field keeps every status change, e.g. "Submitted 2026-11-02;Interview 2026-11-10".
 */
public class Application {
    public static final String SUBMITTED = "Submitted";
    public static final String UNDER_REVIEW = "Under Review";
    public static final String INTERVIEW = "Interview";
    public static final String OFFER = "Offer";
    public static final String ACCEPTED = "Accepted";
    public static final String REJECTED = "Rejected";
    public static final String WITHDRAWN = "Withdrawn";

    // statuses a coordinator can choose from
    public static final String[] COORDINATOR_STATUSES = {UNDER_REVIEW, INTERVIEW, OFFER, ACCEPTED, REJECTED};

    private int id;
    private int studentId;
    private int opportunityId;
    private LocalDate dateApplied;
    private String status;
    private String history;

    // new application
    public Application(int id, int studentId, int opportunityId) {
        this(id, studentId, opportunityId, LocalDate.now(), SUBMITTED, SUBMITTED + " " + LocalDate.now());
    }

    // application loaded from the file
    public Application(int id, int studentId, int opportunityId, LocalDate dateApplied, String status, String history) {
        this.id = id;
        this.studentId = studentId;
        this.opportunityId = opportunityId;
        this.dateApplied = dateApplied;
        this.status = status;
        this.history = history;
    }

    public void changeStatus(String newStatus) {
        status = newStatus;
        history = history + ";" + newStatus + " " + LocalDate.now();
    }

    // once an application reaches one of these it can't change any more
    public boolean isFinished() {
        return status.equals(ACCEPTED) || status.equals(REJECTED) || status.equals(WITHDRAWN);
    }

    public String[] getHistoryEntries() {
        return history.split(";");
    }

    public String toFileString() {
        return id + "|" + studentId + "|" + opportunityId + "|" + dateApplied + "|" + status + "|" + history;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getOpportunityId() { return opportunityId; }
    public LocalDate getDateApplied() { return dateApplied; }
    public String getStatus() { return status; }
    public String getHistory() { return history; }
}
