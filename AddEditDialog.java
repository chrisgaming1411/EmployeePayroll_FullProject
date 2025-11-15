import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AddEditDialog extends JDialog {

    private Employee result = null;
    private JTextField nameField = new JTextField(20);
    private JTextField idField = new JTextField(10);
    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"Regular","Contractual","PartTime"});

    // regular fields
    private JTextField baseField = new JTextField(10);
    private JTextField bonusField = new JTextField(10);
    private JTextField dedField = new JTextField(10);

    // contractual/parttime fields
    private JTextField rateField = new JTextField(10);
    private JTextField daysField = new JTextField(10);
    private JTextField hourlyField = new JTextField(10);
    private JTextField hoursField = new JTextField(10);

    public AddEditDialog(Frame owner, Employee existing) {
        super(owner, true);
        setTitle(existing == null ? "Add Employee" : "Edit Employee");
        setSize(450, 320);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(0,2,5,5));
        form.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        form.add(new JLabel("Type:")); form.add(typeBox);
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("ID:")); form.add(idField);

        form.add(new JLabel("Base Salary:")); form.add(baseField);
        form.add(new JLabel("Bonus:")); form.add(bonusField);
        form.add(new JLabel("Deductions:")); form.add(dedField);

        form.add(new JLabel("Daily Rate:")); form.add(rateField);
        form.add(new JLabel("Days Worked:")); form.add(daysField);

        form.add(new JLabel("Hourly Rate:")); form.add(hourlyField);
        form.add(new JLabel("Hours Worked:")); form.add(hoursField);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton ok = new JButton("OK"); JButton cancel = new JButton("Cancel");
        buttons.add(ok); buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        if (existing != null) populate(existing);

        typeBox.addActionListener(e -> updateFieldVisibility());
        updateFieldVisibility();

        ok.addActionListener(e -> {
            String type = (String)typeBox.getSelectedItem();
            String name = nameField.getText().trim();
            String id = idField.getText().trim();
            if (name.isEmpty() || id.isEmpty()) { JOptionPane.showMessageDialog(this, "Name and ID required"); return; }
            try {
                switch (type) {
                    case "Regular" -> {
                        double base = Double.parseDouble(baseField.getText());
                        double bonus = Double.parseDouble(bonusField.getText());
                        double ded = Double.parseDouble(dedField.getText());
                        result = new RegularEmployee(name, id, base, bonus, ded);
                    }
                    case "Contractual" -> {
                        double rate = Double.parseDouble(rateField.getText());
                        int days = Integer.parseInt(daysField.getText());
                        result = new ContractualEmployee(name, id, rate, days);
                    }
                    case "PartTime" -> {
                        double hourly = Double.parseDouble(hourlyField.getText());
                        int hours = Integer.parseInt(hoursField.getText());
                        result = new PartTimeEmployee(name, id, hourly, hours);
                    }
                }
                setVisible(false);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Please enter valid numbers"); }
        });

        cancel.addActionListener(e -> { result = null; setVisible(false); });
    }

    private void populate(Employee e) {
        typeBox.setSelectedItem(e.getType());
        nameField.setText(e.getName());
        idField.setText(e.getId());
        if (e instanceof RegularEmployee re) {
            baseField.setText(Double.toString(re.getBaseSalary()));
            bonusField.setText(Double.toString(re.getBonus()));
            dedField.setText(Double.toString(re.getDeductions()));
        } else if (e instanceof ContractualEmployee ce) {
            rateField.setText(Double.toString(ce.getDailyRate()));
            daysField.setText(Integer.toString(ce.getDaysWorked()));
        } else if (e instanceof PartTimeEmployee pe) {
            hourlyField.setText(Double.toString(pe.getHourlyRate()));
            hoursField.setText(Integer.toString(pe.getHoursWorked()));
        }
    }

    private void updateFieldVisibility() {
        String type = (String)typeBox.getSelectedItem();
        baseField.setEnabled(type.equals("Regular"));
        bonusField.setEnabled(type.equals("Regular"));
        dedField.setEnabled(type.equals("Regular"));

        rateField.setEnabled(type.equals("Contractual"));
        daysField.setEnabled(type.equals("Contractual"));

        hourlyField.setEnabled(type.equals("PartTime"));
        hoursField.setEnabled(type.equals("PartTime"));
    }

    public Employee getResult() { return result; }
}
