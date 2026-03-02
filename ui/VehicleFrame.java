package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

class VehicleFrame extends JFrame {

    private JTextField nameField, typeField, baseKmField, baseAmountField, extraPerKmField;
    private JComboBox<String> statusBox;
    private JTable table;
    private DefaultTableModel model;
    private JButton saveBtn, deleteBtn, clearBtn;

    private int selectedVehicleId = -1; // internal ID storage

    public VehicleFrame() {

        setTitle("Vehicle Management");
        setSize(1000, 550);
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
        formPanel.add(new JLabel("Vehicle Name"), gbc);

        gbc.gridx = 1;
        nameField = new JTextField(12);
        formPanel.add(nameField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Vehicle Type"), gbc);

        gbc.gridx = 3;
        typeField = new JTextField(10);
        formPanel.add(typeField, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Base KM"), gbc);

        gbc.gridx = 1;
        baseKmField = new JTextField(6);
        formPanel.add(baseKmField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Base Amount"), gbc);

        gbc.gridx = 3;
        baseAmountField = new JTextField(10);
        formPanel.add(baseAmountField, gbc);

        gbc.gridx = 4;
        formPanel.add(new JLabel("Extra Per KM"), gbc);

        gbc.gridx = 5;
        extraPerKmField = new JTextField(10);
        formPanel.add(extraPerKmField, gbc);

        gbc.gridx = 6;
        formPanel.add(new JLabel("Status"), gbc);

        gbc.gridx = 7;
        statusBox = new JComboBox<>(new String[] { "Available", "Rented", "Maintenance" });
        formPanel.add(statusBox, gbc);

        // Row 3 - Buttons
        gbc.gridx = 2;
        gbc.gridy = 2;
        saveBtn = new JButton("Save");
        formPanel.add(saveBtn, gbc);

        gbc.gridx = 3;
        deleteBtn = new JButton("Delete");
        formPanel.add(deleteBtn, gbc);

        gbc.gridx = 4;
        clearBtn = new JButton("Clear");
        formPanel.add(clearBtn, gbc);

        // Table
        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);

        add(formPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadVehicles();

        saveBtn.addActionListener(e -> saveVehicle());
        deleteBtn.addActionListener(e -> deleteVehicle());
        clearBtn.addActionListener(e -> clearFields());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();

                selectedVehicleId = Integer.parseInt(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                typeField.setText(model.getValueAt(row, 2).toString());
                baseKmField.setText(model.getValueAt(row, 3).toString());
                baseAmountField.setText(model.getValueAt(row, 4).toString());
                extraPerKmField.setText(model.getValueAt(row, 5).toString());
                statusBox.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });

        setVisible(true);
    }

    private void loadVehicles() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT * FROM vehicle").executeQuery();
            model = buildTableModel(rs);
            table.setModel(model);
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void saveVehicle() {
        try {
            Connection con = DBConnection.getConnection();

            if (selectedVehicleId == -1) {

                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO vehicle(vehicle_name, vehicle_type, base_km, base_amount, extra_per_km, status) VALUES(?,?,?,?,?,?)");
                pst.setString(1, nameField.getText());
                pst.setString(2, typeField.getText());
                pst.setInt(3, Integer.parseInt(baseKmField.getText()));
                pst.setDouble(4, Double.parseDouble(baseAmountField.getText()));
                pst.setDouble(5, Double.parseDouble(extraPerKmField.getText()));
                pst.setString(6, statusBox.getSelectedItem().toString());
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Vehicle Inserted");

            } else {

                PreparedStatement pst = con.prepareStatement(
                        "UPDATE vehicle SET vehicle_name=?, vehicle_type=?, base_km=?, base_amount=?, extra_per_km=?, status=? WHERE vehicle_id=?");
                pst.setString(1, nameField.getText());
                pst.setString(2, typeField.getText());
                pst.setInt(3, Integer.parseInt(baseKmField.getText()));
                pst.setDouble(4, Double.parseDouble(baseAmountField.getText()));
                pst.setDouble(5, Double.parseDouble(extraPerKmField.getText()));
                pst.setString(6, statusBox.getSelectedItem().toString());
                pst.setInt(7, selectedVehicleId);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Vehicle Updated");
            }

            con.close();
            loadVehicles();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteVehicle() {

        if (selectedVehicleId == -1) {
            JOptionPane.showMessageDialog(this, "Select a record first");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(
                    "DELETE FROM vehicle WHERE vehicle_id=?");
            pst.setInt(1, selectedVehicleId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle Deleted");

            con.close();
            loadVehicles();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
        selectedVehicleId = -1;
        nameField.setText("");
        typeField.setText("");
        baseKmField.setText("");
        baseAmountField.setText("");
        extraPerKmField.setText("");
        statusBox.setSelectedItem("Available");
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