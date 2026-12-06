package project8;

/**
 * An industry professional or alumni member who mentors students.
 */
public class Mentor extends Person {
    private String company;
    private String jobTitle;
    private int yearsExperience;
    private String experience;      // short description of work history
    private String[] expertise;     // technical skills
    private String[] careerAreas;   // career fields they can advise on
    private int maxMentees;
    private boolean alumni;

    // used when a mentor first signs up
    public Mentor(int id, String name, String email, String username, String password) {
        this(id, name, email, username, password, "", "", 0, "", new String[0], new String[0], 3, false);
    }

    public Mentor(int id, String name, String email, String username, String password,
                  String company, String jobTitle, int yearsExperience, String experience,
                  String[] expertise, String[] careerAreas, int maxMentees, boolean alumni) {
        super(id, name, email, username, password);
        this.company = company;
        this.jobTitle = jobTitle;
        this.yearsExperience = yearsExperience;
        this.experience = experience;
        this.expertise = expertise;
        this.careerAreas = careerAreas;
        this.maxMentees = maxMentees;
        this.alumni = alumni;
    }

    @Override
    public String getRole() {
        return "Mentor";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Position : " + (jobTitle.isEmpty() ? "-" : jobTitle) + " at " + (company.isEmpty() ? "-" : company));
        System.out.println("Years exp: " + yearsExperience);
        System.out.println("History  : " + (experience.isEmpty() ? "-" : experience));
        System.out.println("Expertise: " + (expertise.length == 0 ? "-" : String.join(", ", expertise)));
        System.out.println("Areas    : " + (careerAreas.length == 0 ? "-" : String.join(", ", careerAreas)));
        System.out.println("Alumni   : " + (alumni ? "Yes" : "No"));
        System.out.println("Max mentees: " + maxMentees);
    }

    @Override
    public String toFileString() {
        return getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName() + "|" + getEmail()
                + "|" + company + "|" + jobTitle + "|" + yearsExperience + "|" + experience
                + "|" + FileManager.joinList(expertise) + "|" + FileManager.joinList(careerAreas)
                + "|" + maxMentees + "|" + alumni;
    }

    @Override
    public String toString() {
        return String.format("%-5d %-20s %-26s %-20s %s", getId(), getName(), jobTitle, company,
                String.join(", ", careerAreas));
    }

    public String getCompany() { return company; }
    public String getJobTitle() { return jobTitle; }
    public int getYearsExperience() { return yearsExperience; }
    public String getExperience() { return experience; }
    public String[] getExpertise() { return expertise; }
    public String[] getCareerAreas() { return careerAreas; }
    public int getMaxMentees() { return maxMentees; }
    public boolean isAlumni() { return alumni; }

    public void setCompany(String company) { this.company = company; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setYearsExperience(int yearsExperience) { this.yearsExperience = yearsExperience; }
    public void setExperience(String experience) { this.experience = experience; }
    public void setExpertise(String[] expertise) { this.expertise = expertise; }
    public void setCareerAreas(String[] careerAreas) { this.careerAreas = careerAreas; }
    public void setMaxMentees(int maxMentees) { this.maxMentees = maxMentees; }
    public void setAlumni(boolean alumni) { this.alumni = alumni; }
}
