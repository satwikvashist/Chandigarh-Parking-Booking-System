package parkingsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 */
public class DBConnection {


    private static final String DB_URL = "jdbc:mysql://localhost:3306/parking_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Harekrishna#1"; 

    private static Connection connection = null;

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Database connection failed!\n\n" +
                            "Error Code: " + e.getErrorCode() + "\n" +
                            "Message: " + e.getMessage() + "\n\n" +
                            "Check:\n" +
                            "1. MySQL server is running in MySQL Workbench\n" +
                            "2. PASSWORD in DBConnection.java matches your MySQL password\n" +
                            "3. You ran database_setup.sql to create parking_db",
                    "DB Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
