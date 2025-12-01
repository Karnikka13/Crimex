import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.border.TitledBorder;

public class AddCaseForm extends JFrame {
    private JTextField nameField, dobField, ageField, officerAssignedField, caseStatusField;
    private JLabel crimeDoneLabel, crimePlaceLabel, crimeDateLabel, evidenceLabel;
    private final String crimeDone, crimePlace, crimeDate, evidence;

    public AddCaseForm(String crimeDone, String crimePlace, String crimeDate, String evidence) {
        this.crimeDone = crimeDone;
        this.crimePlace = crimePlace;
        this.crimeDate = crimeDate;
        this.evidence = evidence;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Add Case Details");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(Color.WHITE);

        JPanel formPanel = createCaseDetailsPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createCaseDetailsPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204)),
                "Case Information",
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

        // Displaying crime details fetched from public_login_records
        crimeDoneLabel = new JLabel("Crime Done: " + crimeDone);
        crimeDoneLabel.setFont(labelFont);
        crimeDoneLabel.setForeground(new Color(60, 60, 60));
        formPanel.add(crimeDoneLabel, gbc);

        crimePlaceLabel = new JLabel("Crime Place: " + crimePlace);
        crimePlaceLabel.setFont(labelFont);
        crimePlaceLabel.setForeground(new Color(60, 60, 60));
        formPanel.add(crimePlaceLabel, gbc);

        crimeDateLabel = new JLabel("Crime Date: " + crimeDate);
        crimeDateLabel.setFont(labelFont);
        crimeDateLabel.setForeground(new Color(60, 60, 60));
        formPanel.add(crimeDateLabel, gbc);

        evidenceLabel = new JLabel("Evidence: " + evidence);
        evidenceLabel.setFont(labelFont);
        evidenceLabel.setForeground(new Color(60, 60, 60));
        formPanel.add(evidenceLabel, gbc);

        // Now add fields for police to enter case-specific details
        addFormRow(formPanel, gbc, "Name:", nameField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Date of Birth:", dobField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Age:", ageField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Officer Assigned:", officerAssignedField = createStyledTextField(), labelFont, fieldFont, row++);
        addFormRow(formPanel, gbc, "Case Status:", caseStatusField = createStyledTextField(), labelFont, fieldFont, row++);

        JButton submitBtn = new JButton("Submit Case");
        styleButton(submitBtn);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> submitCaseDetails());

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

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(0, 153, 204));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
private void submitCaseDetails() {
    String name = nameField.getText().trim();
    String dob = dobField.getText().trim();
    String age = ageField.getText().trim();
    String officerAssigned = officerAssignedField.getText().trim();
    String caseStatus = caseStatusField.getText().trim();

    // Ensure all fields are filled
    if (name.isEmpty() || dob.isEmpty() || age.isEmpty() || officerAssigned.isEmpty() || caseStatus.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all the fields.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String crime = this.crimeDone;
    String evidence = this.evidence;
    String crimePlace = this.crimePlace;
    String crimeDate = this.crimeDate;

    boolean dbSuccess = saveToCasesDatabase(name, dob, age, crime, evidence, crimePlace, crimeDate, officerAssigned, caseStatus);

    if (dbSuccess) {
        boolean deleteSuccess = deleteFromPublicLoginRecords(crime, crimePlace, crimeDate);
        if (deleteSuccess) {
            JOptionPane.showMessageDialog(this, "Case submitted and public record deleted successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Case submitted, but error deleting from public records.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
        dispose();
        new HomePage(); 
    } else {
        JOptionPane.showMessageDialog(this, "Database error. Please contact support.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private boolean saveToCasesDatabase(String name, String dob, String age, String crime, String evidence, String place, String date, String officerAssigned, String caseStatus) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password")) {
            String caseID = generateCaseID(conn);
            String sql = "INSERT INTO cases (case_id, name, dob, age, crime, evidence, crime_place, crime_date, officer_assigned, case_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, caseID);
                ps.setString(2, name);
                ps.setString(3, dob);
                ps.setInt(4, Integer.parseInt(age));  // Convert age to int
                ps.setString(5, crime);
                ps.setString(6, evidence);
                ps.setString(7, place);
                ps.setString(8, date);
                ps.setString(9, officerAssigned);
                ps.setString(10, caseStatus);

                ps.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateCaseID(Connection conn) {
        try {
            String query = "SELECT MAX(CASE_ID) FROM cases";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String lastCaseID = rs.getString(1);
                int nextID = Integer.parseInt(lastCaseID.substring(4)) + 1;
                return "CASE" + String.format("%02d", nextID);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "CASE01";
    }
    private boolean deleteFromPublicLoginRecords(String crime, String place, String date) {
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password")) {
        String sql = "DELETE FROM public_login_records WHERE crime_done = ? AND crime_place = ? AND crime_date = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, crime);
            ps.setString(2, place);
            ps.setString(3, date);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

    public static void main(String[] args) {
        new AddCaseForm("Robbery", "Downtown", "2025-04-01", "Evidence details here");
    }
}
