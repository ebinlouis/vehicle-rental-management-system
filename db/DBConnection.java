package db;

import java.sql.*;
import javax.swing.*;

public class DBConnection {

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    "jdbc:oracle:thin:@127.0.0.1:1521:free",
                    "c##ebinlouis",
                    "ebin1559");

        } catch (Exception e) {
            System.out.println(e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Oracle Connection Failed: " + e.getMessage());
            return null;
        }
    }
}