import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import javax.swing.border.TitledBorder;


public class PublicLogin extends JFrame {
    private JTextField nameField, phoneField, addressField, dobField, emailField;

    public PublicLogin() {
        setTitle("Enter Personal Details");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(Color.WHITE);

        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
    BorderFactory.createLineBorder(new Color(0, 102, 204)),
    "Personal Information",
    TitledBorder.LEFT,
    TitledBorder.TOP,
    new Font("Arial", Font.BOLD, 20)
);
titledBorder.setTitleColor(new Color(0, 102, 204));

formPanel.setBorder(titledBorder);


        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Arial", Font.PLAIN, 18);
        Font fieldFont = new Font("Arial", Font.PLAIN, 16);

        int row = 0;
        addFormRow(formPanel, gbc, "Name:", nameField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Phone No:", phoneField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Address:", addressField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "DOB (YYYY-MM-DD):", dobField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Email:", emailField = createStyledTextField(), labelFont, fieldFont, row++);

        JButton nextBtn = new JButton("Next →");
        styleButton(nextBtn, new Color(0, 153, 204), 20);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(nextBtn, gbc);

        nextBtn.addActionListener(e -> validateAndProceed());
        return formPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, 
                          JTextField field, Font labelFont, Font fieldFont, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(new Color(60, 60, 60));
        
        field.setFont(fieldFont);
        field.setPreferredSize(new Dimension(300, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField() {
        return new JTextField();
    }

    private void styleButton(JButton button, Color bgColor, int fontSize) {
        button.setFont(new Font("Arial", Font.BOLD, fontSize));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void validateAndProceed() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String dob = dobField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty() || dob.isEmpty() || email.isEmpty()) {
            showErrorMessage("Please fill all the fields.");
            return;
        }

        int age = calculateAge(dob);
        if (age < 0) {
            showErrorMessage("Invalid DOB format. Use YYYY-MM-DD.");
            return;
        }

        dispose();
        new CrimeDetailsForm(name, phone, address, dob, age, email);
    }

    private int calculateAge(String dob) {
        try {
            LocalDate birthDate = LocalDate.parse(dob, DateTimeFormatter.ISO_LOCAL_DATE);
            return Period.between(birthDate, LocalDate.now()).getYears();
        } catch (Exception e) {
            return -1;
        }
    }

    // Helper Methods
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 18));
        return label;
    }

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setPreferredSize(new Dimension(200, 30));
        return textField;
    }

    private GridBagConstraints createGbc(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(0, 153, 204));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PublicLogin());
    }
}