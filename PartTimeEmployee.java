public class PartTimeEmployee extends Employee {

    private double hourlyRate;
    private int hoursWorked;

    public PartTimeEmployee(String name, String id, double hourlyRate, int hoursWorked) {
        super(name, id);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public double getHourlyRate() { return hourlyRate; }
    public int getHoursWorked() { return hoursWorked; }

    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public void setHoursWorked(int hoursWorked) { this.hoursWorked = hoursWorked; }

    @Override
    public double computeSalary() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public String toCSV() {
        return String.join(",", getType(), name, id, Double.toString(hourlyRate), Integer.toString(hoursWorked));
    }

    @Override
    public String getType() { return "PartTime"; }
}
