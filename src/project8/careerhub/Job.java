package project8;

import java.time.LocalDate;

public class Job extends Opportunity {
    private String jobType;   // Full-time or Part-time
    private double salary;    // yearly

    public Job(int id, String title, int employerId, String description, String location,
               String[] requiredSkills, double minGpa, LocalDate deadline, int openings, String status,
               String jobType, double salary) {
        super(id, title, employerId, description, location, requiredSkills, minGpa, deadline, openings, status);
        this.jobType = jobType;
        this.salary = salary;
    }

    @Override
    public String getType() {
        return "Job";
    }

    @Override
    public String getExtraDetails() {
        return "Job type   : " + jobType + "\n  Salary     : " + String.format("$%,.0f per year", salary);
    }

    @Override
    public String toFileString() {
        return baseFileString() + "|" + jobType + "|" + salary;
    }

    public String getJobType() { return jobType; }
    public double getSalary() { return salary; }
}
