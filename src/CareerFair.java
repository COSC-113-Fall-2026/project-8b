package project8;

import java.time.LocalDate;
import java.util.Arrays;

public class CareerFair extends CareerEvent {
    private int[] employerIds;   // employers attending the fair

    public CareerFair(int id, String title, LocalDate date, String time, String location,
                      int capacity, String status, String description, int[] employerIds) {
        super(id, title, date, time, location, capacity, status, description);
        this.employerIds = employerIds;
    }

    @Override
    public String getEventType() {
        return "Career Fair";
    }

    @Override
    public String getExtraDetails() {
        return "Employers  : " + employerIds.length + " attending";
    }

    // events.txt line for a fair: FAIR|...common fields...|employerId,employerId
    @Override
    public String toFileString() {
        String ids = "";
        for (int i = 0; i < employerIds.length; i++) {
            ids += (i > 0 ? "," : "") + employerIds[i];
        }
        return "FAIR|" + baseFileString() + "|" + ids;
    }

    public void addEmployer(int employerId) {
        employerIds = Arrays.copyOf(employerIds, employerIds.length + 1);
        employerIds[employerIds.length - 1] = employerId;
    }

    public boolean hasEmployer(int employerId) {
        for (int id : employerIds) {
            if (id == employerId) {
                return true;
            }
        }
        return false;
    }

    public int[] getEmployerIds() { return employerIds; }
}
