package project8;

import java.time.LocalDate;

/**
 * A student and their professional (career) profile.
 */
public class Student extends Person {
    private String major;
    private double gpa;
    private String[] skills;
    private String[] interests;
    private String resume;
    private LocalDate graduationDate;

    // used when a student first registers - profile is filled in later
    public Student(int id, String name, String email, String username, String password) {
        this(id, name, email, username, password, "", 0.0, new String[0], new String[0], "", null);
    }

    // used when loading a full profile from the file
    public Student(int id, String name, String email, String username, String password,
                   String major, double gpa, String[] skills, String[] interests,
                   String resume, LocalDate graduationDate) {
        super(id, name, email, username, password);
        this.major = major;
        setGpa(gpa);
        this.skills = skills;
        this.interests = interests;
        this.resume = resume;
        this.graduationDate = graduationDate;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Major    : " + (major.isEmpty() ? "-" : major));
        System.out.println("GPA      : " + (gpa > 0 ? String.format("%.2f", gpa) : "-"));
        System.out.println("Grad date: " + (graduationDate == null ? "-" : graduationDate));
        System.out.println("Skills   : " + listOrDash(skills));
        System.out.println("Interests: " + listOrDash(interests));
        System.out.println("Resume   : " + (resume.isEmpty() ? "-" : resume));
        System.out.println("Profile  : " + (isProfileComplete() ? "Complete" : "Incomplete"));
    }

    @Override
    public String toFileString() {
        return getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName() + "|" + getEmail()
                + "|" + major + "|" + gpa + "|" + (graduationDate == null ? "" : graduationDate)
                + "|" + FileManager.joinList(skills) + "|" + FileManager.joinList(interests) + "|" + resume;
    }

    // a student needs these filled in before they can apply for anything
    public boolean isProfileComplete() {
        return !major.isEmpty() && gpa > 0 && graduationDate != null
                && skills.length > 0 && interests.length > 0;
    }

    public boolean hasSkill(String skill) {
        return FileManager.containsIgnoreCase(skills, skill);
    }

    private static String listOrDash(String[] list) {
        return list.length == 0 ? "-" : String.join(", ", list);
    }

    public String getMajor() { return major; }
    public double getGpa() { return gpa; }
    public String[] getSkills() { return skills; }
    public String[] getInterests() { return interests; }
    public String getResume() { return resume; }
    public LocalDate getGraduationDate() { return graduationDate; }

    public void setMajor(String major) { this.major = major; }
    public void setSkills(String[] skills) { this.skills = skills; }
    public void setInterests(String[] interests) { this.interests = interests; }
    public void setResume(String resume) { this.resume = resume; }
    public void setGraduationDate(LocalDate graduationDate) { this.graduationDate = graduationDate; }

    public void setGpa(double gpa) {
        if (gpa < 0 || gpa > 4.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
        this.gpa = gpa;
    }
}
