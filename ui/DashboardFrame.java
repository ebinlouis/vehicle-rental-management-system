package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class DashboardFrame extends JFrame implements ActionListener {

    private JButton customerBtn, vehicleBtn, rentalBtn, returnBtn, logoutBtn;

    public DashboardFrame() {

        setTitle("Vehicle Rental System - Dashboard");
        setSize(400, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        customerBtn = createButton("Manage Customers");
        vehicleBtn = createButton("Manage Vehicles");
        rentalBtn = createButton("Create Rental");
        returnBtn = createButton("Return & Payment");
        logoutBtn = createButton("Logout");

        panel.add(customerBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(vehicleBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(rentalBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(returnBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(logoutBtn);

        add(panel);

        customerBtn.addActionListener(this);
        vehicleBtn.addActionListener(this);
        rentalBtn.addActionListener(this);
        returnBtn.addActionListener(this);
        logoutBtn.addActionListener(this);

        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(220, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        return button;
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == customerBtn) new CustomerFrame();
        else if (e.getSource() == vehicleBtn) new VehicleFrame();
        else if (e.getSource() == rentalBtn) new RentalFrame();
        else if (e.getSource() == returnBtn) new ReturnFrame();
        else if (e.getSource() == logoutBtn) {
            dispose();
            new LoginFrame();
        }
    }
}