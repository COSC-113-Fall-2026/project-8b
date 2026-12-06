package project8;

import java.time.LocalDate;

public class Internship extends Opportunity {
    private String duration;   // e.g. "Summer 2027, 12 weeks"
    private double hourlyPay;

    public Internship(int id, String title, int employerId, String description, String location,
                      String[] requiredSkills, double minGpa, LocalDate deadline, int openings, String status,
                      String duration, double hourlyPay) {
        super(id, title, employerId, description, location, requiredSkills, minGpa, deadline, openings, status);
        this.duration = duration;
        this.hourlyPay = hourlyPay;
    }

    @Override
    public String getType() {
        return "Internship";
    }

    @Override
    public String getExtraDetails() {
        return "Duration   : " + duration + "\n  Pay        : " + (hourlyPay > 0 ? "$" + hourlyPay + "/hour" : "Unpaid");
    }

    @Override
    public String toFileString() {
        return baseFileString() + "|" + duration + "|" + hourlyPay;
    }

    public String getDuration() { return duration; }
    public double getHourlyPay() { return hourlyPay; }
}
