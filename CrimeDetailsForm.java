import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import javax.swing.border.TitledBorder;

public class CrimeDetailsForm extends JFrame {
    private JTextField crimeField, dateField, placeField, evidenceField;
    private final String name, phone, address, dob, email;
    private final int age;

    public CrimeDetailsForm(String name, String phone, String address, String dob, int age, String email) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dob = dob;
        this.age = age;
        this.email = email;
        initializeUI();
    }

    private void initializeUI() {
    setTitle("Enter Crime Details");
    setExtendedState(JFrame.MAXIMIZED_BOTH);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    topPanel.setBackground(Color.WHITE);

    JButton backButton = new JButton("← Back");
    styleButton(backButton, new Color(204, 0, 0), 16);
    topPanel.add(backButton);

    backButton.addActionListener(e -> {
        dispose();  // Close the current CrimeDetailsForm
        new HomePage();  // Open HomePage
    });

    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
    mainPanel.setBackground(Color.WHITE);

    JPanel formPanel = createCrimeDetailsPanel();
    mainPanel.add(formPanel, BorderLayout.CENTER);

    add(topPanel, BorderLayout.NORTH); // Add top panel (with Back button) at the top
    add(mainPanel, BorderLayout.CENTER);

    setVisible(true);
}


    private JPanel createCrimeDetailsPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)), 
            "Crime Information",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 20),
            new Color(0, 102, 204)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Arial", Font.PLAIN, 18);
        Font fieldFont = new Font("Arial", Font.PLAIN, 16);

        int row = 0;
        addFormRow(formPanel, gbc, "Crime Type:", crimeField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Date (YYYY-MM-DD):", dateField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Place:", placeField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Evidence:", evidenceField = createStyledTextField(), labelFont, fieldFont, row++);

        JButton submitBtn = new JButton("Submit Report");
        styleButton(submitBtn, new Color(0, 153, 51), 20);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> submitCrimeDetails());
        return formPanel;
    }

    // Reuse helper methods from PublicLogin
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
    
    private void showSuccessMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
}

private void showWarningMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
}

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, 
                          JTextField field, Font labelFont, Font fieldFont, int row) {
        // Same implementation as in PublicLogin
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
        // Same implementation as in PublicLogin
        return new JTextField();
    }

    private void styleButton(JButton button, Color bgColor, int fontSize) {
        // Same implementation as in PublicLogin
         button.setFont(new Font("Arial", Font.BOLD, fontSize));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private void submitCrimeDetails() {
        String crime = crimeField.getText().trim();
        String date = dateField.getText().trim();
        String place = placeField.getText().trim();
        String evidence = evidenceField.getText().trim();

        if (crime.isEmpty() || date.isEmpty() || place.isEmpty() || evidence.isEmpty()) {
            showErrorMessage("Please fill all the fields.");
            return;
        }

        boolean dbSuccess = saveToDatabase(crime, date, place, evidence);
        boolean emailSuccess = sendEmailToPolice(crime, date, place, evidence);

        if (dbSuccess && emailSuccess) {
    String caseRef = generateCaseNumber();
    showSuccessMessage("Report submitted successfully!\nCase reference: " + caseRef);
    dispose(); 
    new HomePage(); 
}
else if (!dbSuccess) {
            showErrorMessage("Database error. Please contact support.");
        } else {
            showWarningMessage("Email sending failed. Your report was submitted but police weren't notified.");
        }
    }

    private boolean saveToDatabase(String crime, String date, String place, String evidence) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password")) {
            String sql = "INSERT INTO public_login_records (name, phone, address, dob, age, email, crime_done, crime_date, crime_place, evidence) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, address);
                ps.setString(4, dob);
                ps.setInt(5, age);
                ps.setString(6, email);
                ps.setString(7, crime);
                ps.setString(8, date);
                ps.setString(9, place);
                ps.setString(10, evidence);

                ps.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean sendEmailToPolice(String crime, String date, String place, String evidence) {
        final String senderEmail = "karnikka.rs10a@gmail.com"; // Replace with your email
        final String senderPassword = "aemw rrlj bdpv tgpv"; // Replace with your app password
        final String recipient = "sathiyaram20@gmail.com"; // Replace with police email

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        try {
            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            message.setSubject("New Crime Report: " + crime);

            String emailBody = String.format(
                "NEW CRIME REPORT\n\n" +
                "Reporter Details:\n" +
                "Name: %s\nPhone: %s\nEmail: %s\n\n" +
                "Crime Details:\n" +
                "Type: %s\nDate: %s\nPlace: %s\nEvidence: %s\n\n" +
                "Case Reference: %s",
                name, phone, email, crime, date, place, evidence, generateCaseNumber()
            );

            message.setText(emailBody);
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateCaseNumber() {
        return "CASE-" + System.currentTimeMillis();
    }
}