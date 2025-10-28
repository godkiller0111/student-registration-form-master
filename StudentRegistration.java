import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class StudentRegistration extends JFrame {
    private JTextField nameField, idField, emailField, phoneField;
    private JButton submitButton;

    public StudentRegistration() {
        setTitle("Student Registration Form");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 2));

        add(new JLabel("ID:"));
        idField = new JTextField();
        add(idField);

        add(new JLabel("Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Phone:"));
        phoneField = new JTextField();
        add(phoneField);

        submitButton = new JButton("Submit");
        submitButton.addActionListener(new SubmitAction());
        add(submitButton);

        setVisible(true);
    }

    private class SubmitAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idText = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (!validateInputs(idText, name, email, phone)) {
                return;
            }

            int id = Integer.parseInt(idText);

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO students (id, name, email, phone) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, id);
                stmt.setString(2, name);
                stmt.setString(3, email);
                stmt.setString(4, phone);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(null, "Student registered successfully!");
                clearFields();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error registering student: " + ex.getMessage());
            }
        }
    }

    private boolean validateInputs(String idText, String name, String email, String phone) {
        if (idText.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are required!");
            return false;
        }

        try {
            Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID must be a number!");
            return false;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format!");
            return false;
        }

        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(null, "Invalid phone number format! Use digits only, 10-15 characters.");
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pat = Pattern.compile(emailRegex);
        return pat.matcher(email).matches();
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10,15}");
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentRegistration::new);
    }
}
