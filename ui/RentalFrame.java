package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

class RentalFrame extends JFrame {

    private JComboBox<ComboItem> customerBox, vehicleBox;
    private JSpinner dateSpinner;
    private JTable table;
    private DefaultTableModel model;

    // private int selectedRentalId = -1;

    public RentalFrame() {

        setTitle("Rental Management");
        setSize(900, 500);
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
        formPanel.add(new JLabel("Customer"), gbc);

        gbc.gridx = 1;
        customerBox = new JComboBox<>();
        formPanel.add(customerBox, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Vehicle"), gbc);

        gbc.gridx = 3;
        vehicleBox = new JComboBox<>();
        formPanel.add(vehicleBox, gbc);

        gbc.gridx = 4;
        formPanel.add(new JLabel("Rental Date"), gbc);

        gbc.gridx = 5;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        formPanel.add(dateSpinner, gbc);

        // Row 2 - Buttons
        gbc.gridx = 2;
        gbc.gridy = 1;
        JButton saveBtn = new JButton("Create Rental");
        formPanel.add(saveBtn, gbc);

        JButton clearBtn = new JButton("Clear");
        gbc.gridx = 3;
        formPanel.add(clearBtn, gbc);

        // Table
        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);

        add(formPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadCustomers();
        loadAvailableVehicles();
        loadRentals();

        saveBtn.addActionListener(e -> saveRental());
        clearBtn.addActionListener(e -> clearFields());

        setVisible(true);
    }

    private void loadCustomers() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT customer_id, name FROM customer").executeQuery();

            customerBox.removeAllItems();

            while (rs.next()) {
                customerBox.addItem(new ComboItem(rs.getInt(1), rs.getString(2)));
            }

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadAvailableVehicles() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                    "SELECT vehicle_id, vehicle_name FROM vehicle WHERE status='Available'")
                    .executeQuery();

            vehicleBox.removeAllItems();

            while (rs.next()) {
                vehicleBox.addItem(new ComboItem(rs.getInt(1), rs.getString(2)));
            }

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadRentals() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                    "SELECT r.rental_id AS RENTAL_ID, c.name AS CUSTOMER_NAME, v.vehicle_name AS VEHICLE_NAME, " +
                            "r.rental_date AS RENTAL_DATE, r.total_km AS TOTAL_KM, r.total_amount AS TOTAL_AMOUNT, r.rental_status AS RENTAL_STATUS "
                            +
                            "FROM rental r " +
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

    private void saveRental() {

        try {
            if (customerBox.getSelectedItem() == null || vehicleBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Select customer and vehicle");
                return;
            }

            ComboItem selectedCustomer = (ComboItem) customerBox.getSelectedItem();
            int customerId = selectedCustomer.id;

            ComboItem selectedVehicle = (ComboItem) vehicleBox.getSelectedItem();
            int vehicleId = selectedVehicle.id;

            Connection con = DBConnection.getConnection();

            PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO rental(customer_id, vehicle_id, rental_date, rental_status) VALUES(?,?,?,?)");

            pst.setInt(1, customerId);
            pst.setInt(2, vehicleId);
            pst.setDate(3, new java.sql.Date(((java.util.Date) dateSpinner.getValue()).getTime()));
            pst.setString(4, "Rented");

            pst.executeUpdate();

            // Update vehicle status
            PreparedStatement pst2 = con.prepareStatement(
                    "UPDATE vehicle SET status='Rented' WHERE vehicle_id=?");
            pst2.setInt(1, vehicleId);
            pst2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Rental Created Successfully");

            con.close();

            loadRentals();
            loadAvailableVehicles();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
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

    static class ComboItem {
        int id;
        String name;

        public ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}