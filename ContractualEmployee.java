public class ContractualEmployee extends Employee {

    private double dailyRate;
    private int daysWorked;

    public ContractualEmployee(String name, String id, double dailyRate, int daysWorked) {
        super(name, id);
        this.dailyRate = dailyRate;
        this.daysWorked = daysWorked;
    }

    public double getDailyRate() { return dailyRate; }
    public int getDaysWorked() { return daysWorked; }

    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public void setDaysWorked(int daysWorked) { this.daysWorked = daysWorked; }

    @Override
    public double computeSalary() {
        return dailyRate * daysWorked;
    }

    @Override
    public String toCSV() {
        return String.join(",", getType(), name, id, Double.toString(dailyRate), Integer.toString(daysWorked));
    }

    @Override
    public String getType() { return "Contractual"; }
}
