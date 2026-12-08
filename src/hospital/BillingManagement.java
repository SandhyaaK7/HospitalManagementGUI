
package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class BillingManagement extends JFrame {

    JTextField billIdField, patientIdField,
            consultationField, medicineField, roomField, totalField;

    JComboBox<String> statusBox;
    JTable table;
    DefaultTableModel model;

    public BillingManagement() {

        setTitle("Billing Management");
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        Color blue = new Color(41, 128, 185);
        Color lightBlue = new Color(230, 242, 250);

        // Heading
        JLabel heading = new JLabel("BILLING MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(blue);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 15, 10));
        add(heading, BorderLayout.NORTH);

        // Input fields
        billIdField = new JTextField();
        patientIdField = new JTextField();
        consultationField = new JTextField();
        medicineField = new JTextField();
        roomField = new JTextField();

        totalField = new JTextField();
        totalField.setEditable(false);

        statusBox = new JComboBox<>(
                new String[]{"Pending", "Paid"});

        // Form
        JPanel form = new JPanel(new GridLayout(3, 3, 20, 15));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        form.setBackground(lightBlue);

        form.add(createFieldPanel("Bill ID:", billIdField));
        form.add(createFieldPanel("Patient ID:", patientIdField));
        form.add(createFieldPanel("Consultation Fee:", consultationField));
        form.add(createFieldPanel("Medicine Fee:", medicineField));
        form.add(createFieldPanel("Room Fee:", roomField));
        form.add(createFieldPanel("Total Amount:", totalField));
        form.add(createFieldPanel("Payment Status:", statusBox));
        form.add(new JPanel());
        form.add(new JPanel());

        // Buttons
        JButton calculateButton = new JButton("Calculate Total");
        JButton generateButton = new JButton("Generate Bill");
        JButton updateButton = new JButton("Update Status");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        JButton[] buttons = {
                calculateButton, generateButton, updateButton,
                deleteButton, searchButton, clearButton
        };

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttonPanel.setBackground(lightBlue);

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setPreferredSize(new Dimension(155, 42));
            button.setBackground(blue);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            buttonPanel.add(button);
        }

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.CENTER);

        // Table
        String[] columns = {
                "Bill ID", "Patient ID", "Consultation Fee",
                "Medicine Fee", "Room Fee", "Total Amount",
                "Payment Status"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(lightBlue);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadBills();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1000, 250));
        add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        calculateButton.addActionListener(e -> calculateTotal());
        generateButton.addActionListener(e -> generateBill());
        updateButton.addActionListener(e -> updateStatus());
        deleteButton.addActionListener(e -> deleteBill());
        searchButton.addActionListener(e -> searchBill());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedBill();
            }
        });

        setVisible(true);
    }

    private JPanel createFieldPanel(String labelText, JComponent field) {

        JPanel panel = new JPanel(new BorderLayout(5, 8));
        panel.setBackground(new Color(230, 242, 250));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        field.setPreferredSize(new Dimension(200, 38));
        field.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private double[] getFees() {

        double consultation = Double.parseDouble(
                consultationField.getText().trim());

        double medicine = Double.parseDouble(
                medicineField.getText().trim());

        double room = Double.parseDouble(
                roomField.getText().trim());

        if (consultation < 0 || medicine < 0 || room < 0) {
            throw new IllegalArgumentException();
        }

        return new double[]{consultation, medicine, room};
    }

    private void calculateTotal() {

        try {
            double[] fees = getFees();
            double total = fees[0] + fees[1] + fees[2];

            totalField.setText(String.format("%.2f", total));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid fee amounts.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Fees cannot be negative.");
        }
    }

    private void generateBill() {

        String billId = billIdField.getText().trim();
        String patientId = patientIdField.getText().trim();

        if (billId.isEmpty() || patientId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter Bill ID and Patient ID.");
            return;
        }

        try {
            if (Integer.parseInt(patientId) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Patient ID must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Patient ID must be a number.");
            return;
        }

        if (findBill(billId) != -1) {
            JOptionPane.showMessageDialog(this,
                    "Bill ID already exists.");
            return;
        }

        try {
            double[] fees = getFees();
            double total = fees[0] + fees[1] + fees[2];

            totalField.setText(String.format("%.2f", total));

            model.addRow(new Object[]{
                    billId,
                    patientId,
                    String.format("%.2f", fees[0]),
                    String.format("%.2f", fees[1]),
                    String.format("%.2f", fees[2]),
                    String.format("%.2f", total),
                    statusBox.getSelectedItem()
            });

            saveBills();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Bill generated successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid fee amounts.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Fees cannot be negative.");
        }
    }

    private void updateStatus() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a bill first.");
            return;
        }

        model.setValueAt(statusBox.getSelectedItem(), row, 6);

        saveBills();
        clearFields();

        JOptionPane.showMessageDialog(this,
                "Payment status updated!");
    }

    private void deleteBill() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a bill to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this bill?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            model.removeRow(row);
            saveBills();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Bill deleted successfully!");
        }
    }

    private void searchBill() {

        String id = billIdField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a Bill ID.");
            return;
        }

        int row = findBill(id);

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Bill not found.");
        } else {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(
                    table.getCellRect(row, 0, true));
        }
    }

    private int findBill(String id) {

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    private void showSelectedBill() {

        int row = table.getSelectedRow();

        if (row != -1) {
            billIdField.setText(model.getValueAt(row, 0).toString());
            patientIdField.setText(model.getValueAt(row, 1).toString());
            consultationField.setText(
                    model.getValueAt(row, 2).toString());
            medicineField.setText(
                    model.getValueAt(row, 3).toString());
            roomField.setText(model.getValueAt(row, 4).toString());
            totalField.setText(model.getValueAt(row, 5).toString());
            statusBox.setSelectedItem(
                    model.getValueAt(row, 6).toString());
        }
    }

    private void clearFields() {

        billIdField.setText("");
        patientIdField.setText("");
        consultationField.setText("");
        medicineField.setText("");
        roomField.setText("");
        totalField.setText("");
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private void saveBills() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("bills.dat"))) {

            for (int i = 0; i < model.getRowCount(); i++) {

                Object[] row = new Object[model.getColumnCount()];

                for (int j = 0; j < model.getColumnCount(); j++) {
                    row[j] = model.getValueAt(i, j);
                }

                out.writeObject(row);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving bills.");
        }
    }

    private void loadBills() {

        File file = new File("bills.dat");

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(file))) {

            while (true) {
                Object[] row = (Object[]) in.readObject();
                model.addRow(row);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading bills.");
        }
    }
}
