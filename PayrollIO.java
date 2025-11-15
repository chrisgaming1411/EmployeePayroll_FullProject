import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollIO {

    private static final String FILE = "employees.csv";

    public static void saveAll(List<Employee> employees) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {
            for (Employee e : employees) {
                bw.write(e.toCSV());
                bw.newLine();
            }
        }
    }

    public static List<Employee> loadAll() throws IOException {
        List<Employee> list = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                String type = parts[0];
                String name = parts[1];
                String id = parts[2];
                try {
                    switch (type) {
                        case "Regular" -> {
                            double base = Double.parseDouble(parts[3]);
                            double bonus = Double.parseDouble(parts[4]);
                            double ded = Double.parseDouble(parts[5]);
                            list.add(new RegularEmployee(name, id, base, bonus, ded));
                        }
                        case "Contractual" -> {
                            double rate = Double.parseDouble(parts[3]);
                            int days = Integer.parseInt(parts[4]);
                            list.add(new ContractualEmployee(name, id, rate, days));
                        }
                        case "PartTime" -> {
                            double hourly = Double.parseDouble(parts[3]);
                            int hours = Integer.parseInt(parts[4]);
                            list.add(new PartTimeEmployee(name, id, hourly, hours));
                        }
                    }
                } catch (Exception ex) {
                    // skip malformed line
                }
            }
        }
        return list;
    }
}
