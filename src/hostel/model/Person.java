package hostel.model;

/** Abstract base class for every person known to the system. */
public abstract class Person {
    private final String id;
    private String name;
    private String phone;

    protected Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public abstract String getRole();

    public String getDetails() {
        return getRole() + ": " + name + " (" + id + ")";
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
