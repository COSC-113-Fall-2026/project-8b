package project8;

/**
 * A company that posts internships and jobs.
 */
public class Employer {
    private int id;
    private String name;
    private String industry;
    private String location;
    private String contactName;
    private String contactEmail;

    public Employer(int id, String name, String industry, String location, String contactName, String contactEmail) {
        this.id = id;
        this.name = name;
        this.industry = industry;
        this.location = location;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
    }

    public String toFileString() {
        return id + "|" + name + "|" + industry + "|" + location + "|" + contactName + "|" + contactEmail;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-27s %-24s %-26s %s", id, name, industry, location, contactEmail);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getIndustry() { return industry; }
    public String getLocation() { return location; }
    public String getContactName() { return contactName; }
    public String getContactEmail() { return contactEmail; }

    public void setName(String name) { this.name = name; }
    public void setIndustry(String industry) { this.industry = industry; }
    public void setLocation(String location) { this.location = location; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
}
