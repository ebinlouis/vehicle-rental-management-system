package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

class CustomerFrame extends JFrame {

    private JTextField idField, nameField, phoneField, emailField, addressField;
    private JTable table;
    private DefaultTableModel model;
    private JButton saveBtn, deleteBtn, clearBtn;

    public CustomerFrame() {

        setTitle("Customer Management");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

            JPanel containerPanel = new JPanel();
            containerPanel.setLayout(new BorderLayout(10, 10));
            containerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            formPanel.setPreferredSize(new Dimension(850, 80));

            idField = new JTextField(5);
            idField.setEditable(false);

            nameField = new JTextField(12);
            phoneField = new JTextField(10);
            emailField = new JTextField(12);
            addressField = new JTextField(12);

            saveBtn = new JButton("Save");
            deleteBtn = new JButton("Delete");
            clearBtn = new JButton("Clear");

            formPanel.add(new JLabel("Name"));
            formPanel.add(nameField);
            formPanel.add(new JLabel("Phone"));
            formPanel.add(phoneField);
            formPanel.add(new JLabel("Email"));
            formPanel.add(emailField);
            formPanel.add(new JLabel("Address"));
            formPanel.add(addressField);
            formPanel.add(saveBtn);
            formPanel.add(deleteBtn);
            formPanel.add(clearBtn);

            table = new JTable();
            JScrollPane scrollPane = new JScrollPane(table);

            containerPanel.add(formPanel, BorderLayout.NORTH);
            containerPanel.add(scrollPane, BorderLayout.CENTER);

            add(containerPanel);


        loadCustomers();

        saveBtn.addActionListener(e -> saveCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        clearBtn.addActionListener(e -> clearFields());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                phoneField.setText(model.getValueAt(row, 2).toString());
                emailField.setText(model.getValueAt(row, 3).toString());
                addressField.setText(model.getValueAt(row, 4).toString());
            }
        });

        setVisible(true);
    }

    private void loadCustomers() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT * FROM customer").executeQuery();
            model = buildTableModel(rs);
            table.setModel(model);
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void saveCustomer() {
        try {
            Connection con = DBConnection.getConnection();

            if (idField.getText().isEmpty()) {

                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO customer(name, phone, email, address) VALUES(?,?,?,?)");
                pst.setString(1, nameField.getText());
                pst.setString(2, phoneField.getText());
                pst.setString(3, emailField.getText());
                pst.setString(4, addressField.getText());
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer Inserted");

            } else {

                PreparedStatement pst = con.prepareStatement(
                        "UPDATE customer SET name=?, phone=?, email=?, address=? WHERE customer_id=?");
                pst.setString(1, nameField.getText());
                pst.setString(2, phoneField.getText());
                pst.setString(3, emailField.getText());
                pst.setString(4, addressField.getText());
                pst.setInt(5, Integer.parseInt(idField.getText()));
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer Updated");
            }

            con.close();
            loadCustomers();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteCustomer() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a record first");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(
                    "DELETE FROM customer WHERE customer_id=?");
            pst.setInt(1, Integer.parseInt(idField.getText()));
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer Deleted");

            con.close();
            loadCustomers();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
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