
package hospital;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Hospital Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color blue = new Color(41, 128, 185);
        Color lightBlue = new Color(225, 240, 250);

        JLabel heading = new JLabel(
                "HOSPITAL MANAGEMENT SYSTEM", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(blue);
        heading.setPreferredSize(new Dimension(950, 75));

        add(heading, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 10, 10));
        sidebar.setBackground(lightBlue);
        sidebar.setPreferredSize(new Dimension(200, 0));

        String[] options = {
                "Patients", "Doctors", "Appointments",
                "Billing", "Exit"
        };

        for (String option : options) {
            JButton button = new JButton(option);
            button.setFont(new Font("Arial", Font.BOLD, 16));
            sidebar.add(button);

            button.addActionListener(e -> {
                switch (option) {
                    case "Patients":
                        new PatientManagement();
                        break;
                    case "Doctors":
                        new DoctorManagement();
                        break;
                    case "Appointments":
                        new AppointmentManagement();
                        break;
                    case "Billing":
                        new BillingManagement();
                        break;
                    case "Exit":
                        System.exit(0);
                        break;
                }
            });
        }

        add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new GridLayout(2, 2, 20, 20));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(50, 40, 50, 40));

        String[] cards = {
                "Patient Management",
                "Doctor Management",
                "Appointment Booking",
                "Billing Management"
        };

        for (String card : cards) {
            JLabel label = new JLabel(card, JLabel.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 20));
            label.setForeground(blue);
            label.setBorder(BorderFactory.createLineBorder(lightBlue, 3));
            content.add(label);
        }

        add(content, BorderLayout.CENTER);

        setVisible(true);
    }
}
