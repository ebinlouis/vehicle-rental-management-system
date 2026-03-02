package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

class ReturnFrame extends JFrame {

    private JComboBox<String> rentalBox;
    private JTextField kmField, amountField;
    private JSpinner dateSpinner;
    private JTable table;
    private DefaultTableModel model;

    public ReturnFrame() {

        setTitle("Return & Payment");
        setSize(950, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Rental (Rented Only)"), gbc);

        gbc.gridx = 1;
        rentalBox = new JComboBox<>();
        formPanel.add(rentalBox, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Total KM Driven"), gbc);

        gbc.gridx = 3;
        kmField = new JTextField(8);
        formPanel.add(kmField, gbc);

        gbc.gridx = 4;
        formPanel.add(new JLabel("Payment Date"), gbc);

        gbc.gridx = 5;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        formPanel.add(dateSpinner, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Calculated Amount"), gbc);

        gbc.gridx = 1;
        amountField = new JTextField(10);
        amountField.setEditable(false);
        formPanel.add(amountField, gbc);

        gbc.gridx = 2;
        JButton calculateBtn = new JButton("Calculate");
        formPanel.add(calculateBtn, gbc);

        gbc.gridx = 3;
        JButton completeBtn = new JButton("Complete Payment");
        formPanel.add(completeBtn, gbc);

        gbc.gridx = 4;
        JButton clearBtn = new JButton("Clear");
        formPanel.add(clearBtn, gbc);

        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);

        add(formPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadRentedRentals();
        loadPayments();

        calculateBtn.addActionListener(e -> calculateAmount());
        completeBtn.addActionListener(e -> completePayment());
        clearBtn.addActionListener(e -> clearFields());

        setVisible(true);
    }

    private void loadRentedRentals() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                    "SELECT r.rental_id, c.name, v.vehicle_name " +
                            "FROM rental r " +
                            "JOIN customer c ON r.customer_id = c.customer_id " +
                            "JOIN vehicle v ON r.vehicle_id = v.vehicle_id " +
                            "WHERE r.rental_status='Rented'")
                    .executeQuery();

            rentalBox.removeAllItems();

            boolean found = false;
            while (rs.next()) {
                found = true;
                rentalBox.addItem(rs.getInt(1) + " - " + rs.getString(2) + " (" + rs.getString(3) + ")");
            }

            if (!found) {
                rentalBox.addItem("No rentals found");
            }

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void calculateAmount() {
        try {

            if (rentalBox.getSelectedItem() == null
                    || rentalBox.getSelectedItem().toString().equals("No rentals found")) {
                JOptionPane.showMessageDialog(this, "No active rental");
                return;
            }

            String selectedRental = rentalBox.getSelectedItem().toString();
            int rentalId = Integer.parseInt(selectedRental.split(" - ")[0]);
            int totalKm = Integer.parseInt(kmField.getText());

            Connection con = DBConnection.getConnection();

            PreparedStatement pst = con.prepareStatement(
                    "SELECT v.base_km, v.base_amount, v.extra_per_km " +
                            "FROM rental r JOIN vehicle v ON r.vehicle_id = v.vehicle_id " +
                            "WHERE r.rental_id=?");

            pst.setInt(1, rentalId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                int baseKm = rs.getInt(1);
                double baseAmount = rs.getDouble(2);
                double extraPerKm = rs.getDouble(3);

                double total;

                if (totalKm <= baseKm) {
                    total = baseAmount;
                } else {
                    total = baseAmount + (totalKm - baseKm) * extraPerKm;
                }

                amountField.setText(String.valueOf(total));
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void completePayment() {

        try {

            if (rentalBox.getSelectedItem() == null
                    || rentalBox.getSelectedItem().toString().equals("No rentals found")) {
                JOptionPane.showMessageDialog(this, "No active rental");
                return;
            }

            String selectedRental = rentalBox.getSelectedItem().toString();
            int rentalId = Integer.parseInt(selectedRental.split(" - ")[0]);
            int totalKm = Integer.parseInt(kmField.getText());
            double amount = Double.parseDouble(amountField.getText());

            Connection con = DBConnection.getConnection();

            // Insert payment
            PreparedStatement pst1 = con.prepareStatement(
                    "INSERT INTO payment(rental_id, payment_date, payment_amount, payment_status) VALUES(?,?,?,?)");

            pst1.setInt(1, rentalId);
            pst1.setDate(2, new java.sql.Date(((java.util.Date) dateSpinner.getValue()).getTime()));
            pst1.setDouble(3, amount);
            pst1.setString(4, "Paid");
            pst1.executeUpdate();

            // Update rental
            PreparedStatement pst2 = con.prepareStatement(
                    "UPDATE rental SET total_km=?, total_amount=?, rental_status='Completed' WHERE rental_id=?");

            pst2.setInt(1, totalKm);
            pst2.setDouble(2, amount);
            pst2.setInt(3, rentalId);
            pst2.executeUpdate();

            // Update vehicle status
            PreparedStatement pst3 = con.prepareStatement(
                    "UPDATE vehicle SET status='Available' WHERE vehicle_id = " +
                            "(SELECT vehicle_id FROM rental WHERE rental_id=?)");

            pst3.setInt(1, rentalId);
            pst3.executeUpdate();

            JOptionPane.showMessageDialog(this, "Payment Completed & Vehicle Returned");

            con.close();

            loadRentedRentals();
            loadPayments();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadPayments() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                    "SELECT p.payment_id AS PAYMENT_ID, c.name AS CUSTOMER, v.vehicle_name AS VEHICLE, " +
                            "p.payment_date AS PAYMENT_DATE, p.payment_amount AS PAYMENT_AMOUNT, p.payment_status AS PAYMENT_STATUS "
                            +
                            "FROM payment p " +
                            "JOIN rental r ON p.rental_id = r.rental_id " +
                            "JOIN customer c ON r.customer_id = c.customer_id " +
                            "JOIN vehicle v ON r.vehicle_id = v.vehicle_id")
                    .executeQuery();
            model = buildTableModel(rs);
            table.setModel(model);
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
        kmField.setText("");
        amountField.setText("");
        dateSpinner.setValue(new java.util.Date());
    }

    private DefaultTableModel buildTableModel(ResultSet rs) throws Exception {

        ResultSetMetaData meta = rs.getMetaData();
        Vector<String> columns = new Vector<>();
        int columnCount = meta.getColumnCount();

        for (int i = 1; i <= columnCount; i++)
            columns.add(meta.getColumnName(i));

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++)
                row.add(rs.getObject(i));
            data.add(row);
        }

        return new DefaultTableModel(data, columns);
    }
}