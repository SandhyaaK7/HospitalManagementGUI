
package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class DoctorManagement extends JFrame {

    JTextField idField, nameField, specializationField,
            phoneField, emailField;

    JTable table;
    DefaultTableModel model;

    public DoctorManagement() {

        setTitle("Doctor Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        Color blue = new Color(41, 128, 185);
        Color lightBlue = new Color(230, 242, 250);

        // Heading
        JLabel heading = new JLabel("DOCTOR MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(blue);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 15, 10));
        add(heading, BorderLayout.NORTH);

        // Input fields
        idField = new JTextField();
        nameField = new JTextField();
        specializationField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();

        // Form panel
        JPanel form = new JPanel(new GridLayout(2, 3, 20, 15));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        form.setBackground(lightBlue);

        form.add(createFieldPanel("Doctor ID:", idField));
        form.add(createFieldPanel("Doctor Name:", nameField));
        form.add(createFieldPanel("Specialization:", specializationField));
        form.add(createFieldPanel("Phone:", phoneField));
        form.add(createFieldPanel("Email:", emailField));
        form.add(new JPanel());

        // Buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        JButton[] buttons = {
                addButton, updateButton, deleteButton,
                searchButton, clearButton
        };

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(lightBlue);

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setPreferredSize(new Dimension(150, 42));
            button.setBackground(blue);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            buttonPanel.add(button);
        }

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.CENTER);

        // Table
        String[] columns = {
                "Doctor ID", "Name", "Specialization", "Phone", "Email"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(lightBlue);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadDoctors();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(950, 250));
        add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addDoctor());
        updateButton.addActionListener(e -> updateDoctor());
        deleteButton.addActionListener(e -> deleteDoctor());
        searchButton.addActionListener(e -> searchDoctor());
        clearButton.addActionListener(e -> clearFields());

        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDoctor();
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

    private void addDoctor() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (id.isEmpty() || name.isEmpty()
                || specialization.isEmpty()
                || phone.isEmpty() || email.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this,
                    "Phone number must contain 10 digits.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid email address.");
            return;
        }

        if (findDoctor(id) != -1) {
            JOptionPane.showMessageDialog(this,
                    "Doctor ID already exists.");
            return;
        }

        model.addRow(new Object[]{
                id, name, specialization, phone, email
        });

        saveDoctors();
        clearFields();

        JOptionPane.showMessageDialog(this,
                "Doctor added successfully!");
    }

    private void updateDoctor() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a doctor to update.");
            return;
        }

        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || specialization.isEmpty()
                || phone.isEmpty() || email.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this,
                    "Phone number must contain 10 digits.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid email address.");
            return;
        }

        model.setValueAt(name, row, 1);
        model.setValueAt(specialization, row, 2);
        model.setValueAt(phone, row, 3);
        model.setValueAt(email, row, 4);

        saveDoctors();
        clearFields();

        JOptionPane.showMessageDialog(this,
                "Doctor updated successfully!");
    }

    private void deleteDoctor() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a doctor to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this doctor?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            model.removeRow(row);
            saveDoctors();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Doctor deleted successfully!");
        }
    }

    private void searchDoctor() {

        String id = idField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a Doctor ID.");
            return;
        }

        int row = findDoctor(id);

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Doctor not found.");
        } else {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(
                    table.getCellRect(row, 0, true));
        }
    }

    private int findDoctor(String id) {

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    private void showSelectedDoctor() {

        int row = table.getSelectedRow();

        if (row != -1) {
            idField.setText(model.getValueAt(row, 0).toString());
            nameField.setText(model.getValueAt(row, 1).toString());
            specializationField.setText(
                    model.getValueAt(row, 2).toString());
            phoneField.setText(model.getValueAt(row, 3).toString());
            emailField.setText(model.getValueAt(row, 4).toString());
        }
    }

    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        specializationField.setText("");
        phoneField.setText("");
        emailField.setText("");
        table.clearSelection();
    }

    private void saveDoctors() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("doctors.dat"))) {

            for (int i = 0; i < model.getRowCount(); i++) {

                Object[] row = new Object[model.getColumnCount()];

                for (int j = 0; j < model.getColumnCount(); j++) {
                    row[j] = model.getValueAt(i, j);
                }

                out.writeObject(row);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving doctor records.");
        }
    }

    private void loadDoctors() {

        File file = new File("doctors.dat");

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
                    "Error loading doctor records.");
        }
    }
}
