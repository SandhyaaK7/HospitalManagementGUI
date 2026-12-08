
package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class AppointmentManagement extends JFrame {

    JTextField appointmentIdField, patientIdField,
            doctorIdField, dateField, timeField;

    JComboBox<String> statusBox;
    JTable table;
    DefaultTableModel model;

    public AppointmentManagement() {

        setTitle("Appointment Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        Color blue = new Color(41, 128, 185);
        Color lightBlue = new Color(230, 242, 250);

        // Heading
        JLabel heading = new JLabel(
                "APPOINTMENT MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(blue);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 15, 10));

        add(heading, BorderLayout.NORTH);

        // Input fields
        appointmentIdField = new JTextField();
        patientIdField = new JTextField();
        doctorIdField = new JTextField();
        dateField = new JTextField();
        timeField = new JTextField();

        statusBox = new JComboBox<>(
                new String[]{"Scheduled", "Completed", "Cancelled"});

        // Form panel
        JPanel form = new JPanel(new GridLayout(2, 3, 20, 15));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        form.setBackground(lightBlue);

        form.add(createFieldPanel("Appointment ID:", appointmentIdField));
        form.add(createFieldPanel("Patient ID:", patientIdField));
        form.add(createFieldPanel("Doctor ID:", doctorIdField));
        form.add(createFieldPanel("Date (DD-MM-YYYY):", dateField));
        form.add(createFieldPanel("Time (HH:MM):", timeField));
        form.add(createFieldPanel("Status:", statusBox));

        // Buttons
        JButton addButton = new JButton("Book Appointment");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        JButton[] buttons = {
                addButton, updateButton, deleteButton,
                searchButton, clearButton
        };

        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(lightBlue);

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setPreferredSize(new Dimension(175, 42));
            button.setBackground(blue);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            buttonPanel.add(button);
        }

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Appointment ID", "Patient ID", "Doctor ID",
                "Date", "Time", "Status"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(lightBlue);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadAppointments();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));

        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addAppointment());
        updateButton.addActionListener(e -> updateAppointment());
        deleteButton.addActionListener(e -> deleteAppointment());
        searchButton.addActionListener(e -> searchAppointment());
        clearButton.addActionListener(e -> clearFields());

        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedAppointment();
            }
        });

        setVisible(true);
    }

    // Creates a label and input field together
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

    private void addAppointment() {

        String appointmentId = appointmentIdField.getText().trim();
        String patientId = patientIdField.getText().trim();
        String doctorId = doctorIdField.getText().trim();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();
        String status = statusBox.getSelectedItem().toString();

        if (appointmentId.isEmpty() || patientId.isEmpty()
                || doctorId.isEmpty() || date.isEmpty()
                || time.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
            return;
        }

        try {
            if (Integer.parseInt(patientId) <= 0
                    || Integer.parseInt(doctorId) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Patient ID and Doctor ID must be positive numbers.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Patient ID and Doctor ID must be numbers.");
            return;
        }

        if (!date.matches("\\d{2}-\\d{2}-\\d{4}")) {
            JOptionPane.showMessageDialog(this,
                    "Enter date in DD-MM-YYYY format.");
            return;
        }

        if (!time.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            JOptionPane.showMessageDialog(this,
                    "Enter time in HH:MM format.");
            return;
        }

        if (findAppointment(appointmentId) != -1) {
            JOptionPane.showMessageDialog(this,
                    "Appointment ID already exists.");
            return;
        }

        model.addRow(new Object[]{
                appointmentId, patientId, doctorId,
                date, time, status
        });

        saveAppointments();
        clearFields();

        JOptionPane.showMessageDialog(this,
                "Appointment booked successfully!");
    }

    private void updateAppointment() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select an appointment to update.");
            return;
        }

        String patientId = patientIdField.getText().trim();
        String doctorId = doctorIdField.getText().trim();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();

        if (patientId.isEmpty() || doctorId.isEmpty()
                || date.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
            return;
        }

        try {
            if (Integer.parseInt(patientId) <= 0
                    || Integer.parseInt(doctorId) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Patient ID and Doctor ID must be positive numbers.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Patient ID and Doctor ID must be numbers.");
            return;
        }

        if (!date.matches("\\d{2}-\\d{2}-\\d{4}")) {
            JOptionPane.showMessageDialog(this,
                    "Enter date in DD-MM-YYYY format.");
            return;
        }

        if (!time.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            JOptionPane.showMessageDialog(this,
                    "Enter time in HH:MM format.");
            return;
        }

        model.setValueAt(patientId, row, 1);
        model.setValueAt(doctorId, row, 2);
        model.setValueAt(date, row, 3);
        model.setValueAt(time, row, 4);
        model.setValueAt(statusBox.getSelectedItem(), row, 5);

        saveAppointments();
        clearFields();

        JOptionPane.showMessageDialog(this,
                "Appointment updated successfully!");
    }

    private void deleteAppointment() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select an appointment to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this appointment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            model.removeRow(row);
            saveAppointments();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Appointment deleted successfully!");
        }
    }

    private void searchAppointment() {

        String id = appointmentIdField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter an Appointment ID.");
            return;
        }

        int row = findAppointment(id);

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Appointment not found.");
        } else {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(
                    table.getCellRect(row, 0, true));
        }
    }

    private int findAppointment(String id) {

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    private void showSelectedAppointment() {

        int row = table.getSelectedRow();

        if (row != -1) {
            appointmentIdField.setText(
                    model.getValueAt(row, 0).toString());
            patientIdField.setText(
                    model.getValueAt(row, 1).toString());
            doctorIdField.setText(
                    model.getValueAt(row, 2).toString());
            dateField.setText(
                    model.getValueAt(row, 3).toString());
            timeField.setText(
                    model.getValueAt(row, 4).toString());
            statusBox.setSelectedItem(
                    model.getValueAt(row, 5).toString());
        }
    }

    private void clearFields() {

        appointmentIdField.setText("");
        patientIdField.setText("");
        doctorIdField.setText("");
        dateField.setText("");
        timeField.setText("");
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private void saveAppointments() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("appointments.dat"))) {

            for (int i = 0; i < model.getRowCount(); i++) {

                Object[] row = new Object[model.getColumnCount()];

                for (int j = 0; j < model.getColumnCount(); j++) {
                    row[j] = model.getValueAt(i, j);
                }

                out.writeObject(row);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving appointments.");
        }
    }

    private void loadAppointments() {

        File file = new File("appointments.dat");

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
                    "Error loading appointments.");
        }
    }
}
