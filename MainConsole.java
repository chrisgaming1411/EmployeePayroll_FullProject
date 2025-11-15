import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.IOException;

public class MainConsole {

    static Scanner sc = new Scanner(System.in);
    static List<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {
        // attempt to load saved employees
        try {
            employees = PayrollIO.loadAll();
            System.out.println("Loaded " + employees.size() + " employees from employees.csv");
        } catch (IOException e) {
            System.out.println("No saved data or failed to load."); 
        }

        int choice;
        do {
            printMenu();
            choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> viewAll();
                case 3 -> computeSalary();
                case 4 -> saveToFile();
                case 5 -> loadFromFile();
                case 6 -> editEmployee();
                case 7 -> deleteEmployee();
                case 8 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 8);
    }

    static void printMenu() {
        System.out.println("\n=== EMPLOYEE PAYROLL SYSTEM (Console) ===");
        System.out.println("1. Add Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Compute Salary");
        System.out.println("4. Save to File");
        System.out.println("5. Load from File");
        System.out.println("6. Edit Employee");
        System.out.println("7. Delete Employee");
        System.out.println("8. Exit");
    }

    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int v = Integer.parseInt(sc.nextLine());
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double v = Double.parseDouble(sc.nextLine());
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static void addEmployee() {
        System.out.println("Select type: 1-Regular,2-Contractual,3-PartTime");
        int t = readInt("Type: ");
        System.out.print("Name: "); String name = sc.nextLine();
        System.out.print("ID: "); String id = sc.nextLine();

        Employee e = null;
        switch (t) {
            case 1 -> {
                double base = readDouble("Base Salary: ");
                double bonus = readDouble("Bonus: ");
                double ded = readDouble("Deductions: ");
                e = new RegularEmployee(name, id, base, bonus, ded);
            }
            case 2 -> {
                double rate = readDouble("Daily Rate: ");
                int days = readInt("Days Worked: ");
                e = new ContractualEmployee(name, id, rate, days);
            }
            case 3 -> {
                double hourly = readDouble("Hourly Rate: ");
                int hours = readInt("Hours Worked: ");
                e = new PartTimeEmployee(name, id, hourly, hours);
            }
            default -> { System.out.println("Invalid type."); return; }
        }
        employees.add(e);
        System.out.println("Employee added."); 
    }

    static void viewAll() {
        if (employees.isEmpty()) { System.out.println("No employees."); return; }
        System.out.println("\nEmployees:"); 
        for (Employee e : employees) {
            System.out.println(e.getType() + " | " + e.getName() + " | " + e.getId() + " | Salary=" + e.computeSalary());
        }
    }

    static Employee findById(String id) {
        for (Employee e : employees) if (e.getId().equalsIgnoreCase(id)) return e;
        return null;
    }

    static void computeSalary() {
        System.out.print("Enter ID: "); String id = sc.nextLine();
        Employee e = findById(id);
        if (e==null) { System.out.println("Not found."); return; }
        if (e instanceof RegularEmployee re) {
            System.out.println("Current bonus=" + re.getBonus() + " deductions=" + re.getDeductions());
            double bonus = readDouble("Enter bonus to apply (or same): ");
            double ded = readDouble("Enter deductions to apply (or same): ");
            re.setBonus(bonus);
            re.setDeductions(ded);
        }
        System.out.println("Computed salary: " + e.computeSalary());
    }

    static void saveToFile() {
        try {
            PayrollIO.saveAll(employees);
            System.out.println("Saved to employees.csv");
        } catch (IOException ex) {
            System.out.println("Failed to save: " + ex.getMessage());
        }
    }

    static void loadFromFile() {
        try {
            employees = PayrollIO.loadAll();
            System.out.println("Loaded " + employees.size() + " employees.");
        } catch (IOException ex) {
            System.out.println("Failed to load: " + ex.getMessage());
        }
    }

    static void editEmployee() {
        System.out.print("Enter ID to edit: "); String id = sc.nextLine();
        Employee e = findById(id);
        if (e==null) { System.out.println("Not found."); return; }
        System.out.println("Editing " + e.getName() + " (" + e.getType() + ")");
        System.out.print("New name (enter to keep): "); String name = sc.nextLine();
        if (!name.isBlank()) e.setName(name);
        if (e instanceof RegularEmployee re) {
            double base = readDouble("Base Salary (current=" + re.getBaseSalary() + "): ");
            re.setBaseSalary(base);
            double bonus = readDouble("Bonus (current=" + re.getBonus() + "): ");
            re.setBonus(bonus);
            double ded = readDouble("Deductions (current=" + re.getDeductions() + "): ");
            re.setDeductions(ded);
        } else if (e instanceof ContractualEmployee ce) {
            double rate = readDouble("Daily Rate (current=" + ce.getDailyRate() + "): ");
            ce.setDailyRate(rate);
            int days = readInt("Days Worked (current=" + ce.getDaysWorked() + "): ");
            ce.setDaysWorked(days);
        } else if (e instanceof PartTimeEmployee pe) {
            double hourly = readDouble("Hourly Rate (current=" + pe.getHourlyRate() + "): ");
            pe.setHourlyRate(hourly);
            int hours = readInt("Hours Worked (current=" + pe.getHoursWorked() + "): ");
            pe.setHoursWorked(hours);
        }
        System.out.println("Updated.");
    }

    static void deleteEmployee() {
        System.out.print("Enter ID to delete: "); String id = sc.nextLine();
        Employee e = findById(id);
        if (e==null) { System.out.println("Not found."); return; }
        System.out.print("Are you sure you want to delete " + e.getName() + "? (y/n): "); String ans = sc.nextLine();
        if (ans.equalsIgnoreCase("y")) {
            employees.remove(e);
            System.out.println("Deleted."); 
        } else System.out.println("Cancelled."); 
    }
}
