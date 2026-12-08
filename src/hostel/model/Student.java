package hostel.model;

public class Student extends Person implements Reportable {
    private String gender;
    private String course;
    private int year;

    public Student(String id, String name, String gender, String course, int year, String phone) {
        super(id, name, phone);
        this.gender = gender;
        this.course = course;
        this.year = year;
    }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    /** Male students live in the "Boys" block, female students in the "Girls" block. */
    public String getHostelBlock() {
        return "Male".equalsIgnoreCase(gender) ? "Boys" : "Girls";
    }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String getDetails() {
        return super.getDetails() + " - " + course + ", Year " + year;
    }

    @Override
    public String toReportLine() {
        return String.format("%-10s %-24s %-7s %-12s Yr %d", getId(), getName(), gender, course, year);
    }
}
