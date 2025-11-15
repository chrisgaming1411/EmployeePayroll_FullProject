public abstract class Employee implements Payable {
    protected String name;
    protected String id;

    public Employee(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String getName() { return name; }
    public String getId() { return id; }

    public void setName(String name) { this.name = name; }
    public void setId(String id) { this.id = id; }

    public abstract String toCSV(); // for saving
    public abstract String getType(); // Regular/Contractual/PartTime
}
