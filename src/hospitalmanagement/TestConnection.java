package hospitalmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class TestConnection {

    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
        String user = "root";

        JPasswordField passwordField = new JPasswordField(20);
        int choice = JOptionPane.showConfirmDialog(
                null,
                passwordField,
                "Enter your MySQL password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = passwordField.getPassword();
        passwordField.setText("");

        try (Connection connection =
                DriverManager.getConnection(url, user, new String(password))) {
            System.out.println("Connection successful!");
        } catch (SQLException error) {
            System.err.println("MySQL error: " + error.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}