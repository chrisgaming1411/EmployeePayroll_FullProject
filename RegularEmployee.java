public class RegularEmployee extends Employee {

    private double baseSalary;
    private double bonus;
    private double deductions;

    public RegularEmployee(String name, String id, double baseSalary, double bonus, double deductions) {
        super(name, id);
        this.baseSalary = baseSalary;
        this.bonus = bonus;
        this.deductions = deductions;
    }

    public double getBaseSalary() { return baseSalary; }
    public double getBonus() { return bonus; }
    public double getDeductions() { return deductions; }

    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }
    public void setBonus(double bonus) { this.bonus = bonus; }
    public void setDeductions(double deductions) { this.deductions = deductions; }

    @Override
    public double computeSalary() {
        return baseSalary + bonus - deductions;
    }

    @Override
    public String toCSV() {
        return String.join(",", getType(), name, id, Double.toString(baseSalary), Double.toString(bonus), Double.toString(deductions));
    }

    @Override
    public String getType() { return "Regular"; }
}
