import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

public class MainGUI extends JFrame {

    private List<Employee> employees = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;

    public MainGUI() {
        setTitle("Employee Payroll - GUI");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // attempt load
        try { employees = PayrollIO.loadAll(); } catch (IOException ignored) {}

        tableModel = new DefaultTableModel(new String[]{"Type","Name","ID","Extra1","Extra2","Salary"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        refreshTable();

        JScrollPane scroll = new JScrollPane(table);

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton computeBtn = new JButton("Compute Salary");
        JButton saveBtn = new JButton("Save");
        JButton loadBtn = new JButton("Load");

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> openEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        computeBtn.addActionListener(e -> computeSelected());
        saveBtn.addActionListener(e -> saveData());
        loadBtn.addActionListener(e -> { loadData(); refreshTable(); });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(addBtn); top.add(editBtn); top.add(deleteBtn); top.add(computeBtn); top.add(saveBtn); top.add(loadBtn);

        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Employee e : employees) {
            String type = e.getType();
            String extra1 = "";
            String extra2 = "";
            if (e instanceof RegularEmployee re) {
                extra1 = "Base:" + re.getBaseSalary();
                extra2 = "Bonus:" + re.getBonus() + " Ded:" + re.getDeductions();
            } else if (e instanceof ContractualEmployee ce) {
                extra1 = "Rate:" + ce.getDailyRate();
                extra2 = "Days:" + ce.getDaysWorked();
            } else if (e instanceof PartTimeEmployee pe) {
                extra1 = "Hourly:" + pe.getHourlyRate();
                extra2 = "Hours:" + pe.getHoursWorked();
            }
            tableModel.addRow(new Object[]{type, e.getName(), e.getId(), extra1, extra2, e.computeSalary()});
        }
    }

    private void openAddDialog() {
        AddEditDialog dlg = new AddEditDialog(this, null);
        dlg.setVisible(true);
        Employee e = dlg.getResult();
        if (e!=null) { employees.add(e); refreshTable(); }
    }

    private void openEditDialog() {
        int r = table.getSelectedRow();
        if (r<0) { JOptionPane.showMessageDialog(this, "Select a row to edit"); return; }
        String id = (String)tableModel.getValueAt(r,2);
        Employee e = findById(id);
        if (e==null) return;
        AddEditDialog dlg = new AddEditDialog(this, e);
        dlg.setVisible(true);
        Employee updated = dlg.getResult();
        if (updated!=null) {
            // replace
            employees.remove(e);
            employees.add(updated);
            refreshTable();
        }
    }

    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r<0) { JOptionPane.showMessageDialog(this, "Select a row to delete"); return; }
        String id = (String)tableModel.getValueAt(r,2);
        Employee e = findById(id);
        if (e==null) return;
        int ans = JOptionPane.showConfirmDialog(this, "Delete " + e.getName() + "?","Confirm", JOptionPane.YES_NO_OPTION);
        if (ans==JOptionPane.YES_OPTION) { employees.remove(e); refreshTable(); }
    }

    private void computeSelected() {
        int r = table.getSelectedRow();
        if (r<0) { JOptionPane.showMessageDialog(this, "Select a row to compute salary"); return; }
        String id = (String)tableModel.getValueAt(r,2);
        Employee e = findById(id);
        if (e==null) return;
        if (e instanceof RegularEmployee re) {
            String bonusStr = JOptionPane.showInputDialog(this, "Enter bonus:", Double.toString(re.getBonus()));
            String dedStr = JOptionPane.showInputDialog(this, "Enter deductions:", Double.toString(re.getDeductions()));
            try {
                double bonus = Double.parseDouble(bonusStr);
                double ded = Double.parseDouble(dedStr);
                re.setBonus(bonus);
                re.setDeductions(ded);
            } catch (Exception ex) { /* ignore */ }
        }
        JOptionPane.showMessageDialog(this, "Salary: " + e.computeSalary());
        refreshTable();
    }

    private void saveData() {
        try { PayrollIO.saveAll(employees); JOptionPane.showMessageDialog(this, "Saved"); } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage()); }
    }

    private void loadData() {
        try { employees = PayrollIO.loadAll(); JOptionPane.showMessageDialog(this, "Loaded " + employees.size()); } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Failed to load: " + ex.getMessage()); }
    }

    private Employee findById(String id) {
        for (Employee e : employees) if (e.getId().equalsIgnoreCase(id)) return e;
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainGUI gui = new MainGUI();
            gui.setVisible(true);
        });
    }
}
