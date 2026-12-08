
package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class PatientManagement extends JFrame {

    JTextField idField, nameField, ageField, diseaseField, phoneField;
    JComboBox<String> genderBox;
    JTable table;
    DefaultTableModel model;

    public PatientManagement() {

        setTitle("Patient Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        Color blue = new Color(41, 128, 185);
        Color lightBlue = new Color(230, 242, 250);

        JLabel heading = new JLabel("PATIENT MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(blue);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 15, 10));
        add(heading, BorderLayout.NORTH);

        // Input fields
        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        diseaseField = new JTextField();
        phoneField = new JTextField();

        genderBox = new JComboBox<>(
                new String[]{"Male", "Female", "Other"});

        // Form
        JPanel form = new JPanel(new GridLayout(2, 3, 20, 15));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        form.setBackground(lightBlue);

        form.add(createFieldPanel("Patient ID:", idField));
        form.add(createFieldPanel("Name:", nameField));
        form.add(createFieldPanel("Age:", ageField));
        form.add(createFieldPanel("Gender:", genderBox));
        form.add(createFieldPanel("Disease:", diseaseField));
        form.add(createFieldPanel("Phone:", phoneField));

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

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.CENTER);

        // Table
        String[] columns = {
                "Patient ID", "Name", "Age",
                "Gender", "Disease", "Phone"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(lightBlue);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadPatients();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(950, 250));
        add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addPatient());
        updateButton.addActionListener(e -> updatePatient());
        deleteButton.addActionListener(e -> deletePatient());
        searchButton.addActionListener(e -> searchPatient());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedPatient();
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

    private void addPatient() {

        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String gender = genderBox.getSelectedItem().toString();
            String disease = diseaseField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || ageText.isEmpty()
                    || disease.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields.");
                return;
            }

            int age = Integer.parseInt(ageText);

            if (age < 1 || age > 120) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid age.");
                return;
            }

            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this,
                        "Phone number must contain 10 digits.");
                return;
            }

            if (findPatient(id) != -1) {
                JOptionPane.showMessageDialog(this,
                        "Patient ID already exists.");
                return;
            }

            model.addRow(new Object[]{
                    id, name, age, gender, disease, phone
            });

            savePatients();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Patient added successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Age must be a number.");
        }
    }

    private void updatePatient() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a patient to update.");
            return;
        }

        try {
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String disease = diseaseField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || ageText.isEmpty()
                    || disease.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields.");
                return;
            }

            int age = Integer.parseInt(ageText);

            if (age < 1 || age > 120) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid age.");
                return;
            }

            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this,
                        "Phone number must contain 10 digits.");
                return;
            }

            model.setValueAt(name, row, 1);
            model.setValueAt(age, row, 2);
            model.setValueAt(genderBox.getSelectedItem(), row, 3);
            model.setValueAt(disease, row, 4);
            model.setValueAt(phone, row, 5);

            savePatients();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Patient updated successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Age must be a number.");
        }
    }

    private void deletePatient() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a patient to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this patient?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            savePatients();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Patient deleted successfully!");
        }
    }

    private void searchPatient() {

        String id = idField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a Patient ID.");
            return;
        }

        int row = findPatient(id);

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Patient not found.");
        } else {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(
                    table.getCellRect(row, 0, true));
        }
    }

    private int findPatient(String id) {

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    private void showSelectedPatient() {

        int row = table.getSelectedRow();

        if (row != -1) {
            idField.setText(model.getValueAt(row, 0).toString());
            nameField.setText(model.getValueAt(row, 1).toString());
            ageField.setText(model.getValueAt(row, 2).toString());
            genderBox.setSelectedItem(model.getValueAt(row, 3));
            diseaseField.setText(model.getValueAt(row, 4).toString());
            phoneField.setText(model.getValueAt(row, 5).toString());
        }
    }

    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        diseaseField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    private void savePatients() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("patients.dat"))) {

            for (int i = 0; i < model.getRowCount(); i++) {
                Object[] row = new Object[model.getColumnCount()];

                for (int j = 0; j < model.getColumnCount(); j++) {
                    row[j] = model.getValueAt(i, j);
                }

                out.writeObject(row);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving patient records.");
        }
    }

    private void loadPatients() {

        File file = new File("patients.dat");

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
                    "Error loading patient records.");
        }
    }
}
