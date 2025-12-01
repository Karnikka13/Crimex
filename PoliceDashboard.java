import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.table.DefaultTableModel;
import java.util.Map;
import java.util.HashMap;

import javax.swing.border.TitledBorder;

public class PoliceDashboard extends JFrame {

    private JPanel rightPanel;
    private JButton searchBtn; 

    public PoliceDashboard(String username) {
        setTitle("Police Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // === Left Panel ===
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(30, 30, 30));
        leftPanel.setPreferredSize(new Dimension(300, getHeight()));

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel optionsLabel = new JLabel("Options:");
        optionsLabel.setForeground(Color.LIGHT_GRAY);
        optionsLabel.setFont(new Font("Arial", Font.BOLD, 20));
        optionsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(welcomeLabel);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(optionsLabel);
        leftPanel.add(Box.createVerticalStrut(20));
        
        JButton newBtn= new JButton("New Cases");
        JButton viewBtn = new JButton("View Records");
        JButton addBtn = new JButton("Add Record");
        searchBtn = new JButton("Search Records"); // Initialized here
        JButton manageBtn = new JButton("Manage Records");
        JButton logoutBtn = new JButton("Logout");

        Font btnFont = new Font("Arial", Font.PLAIN, 14);
        JButton[] buttons = {newBtn,viewBtn, addBtn, searchBtn, manageBtn};
        for (JButton btn : buttons) {
            btn.setFont(btnFont);
            btn.setMaximumSize(new Dimension(200, 35));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setBackground(new Color(0, 102, 204));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            leftPanel.add(Box.createVerticalStrut(15));
            leftPanel.add(btn);
        }

        leftPanel.add(Box.createVerticalStrut(30));
        logoutBtn.setFont(btnFont);
        logoutBtn.setMaximumSize(new Dimension(200, 35));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setBackground(Color.RED);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        leftPanel.add(logoutBtn);
        leftPanel.add(Box.createVerticalGlue());

        rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);

        showContent("Welcome to Police Dashboard");

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setVisible(true);

        viewBtn.addActionListener(e -> showWeeklyRecords()); 
        addBtn.addActionListener(e -> showAddRecordForm());
        
searchBtn.addActionListener(e -> {
    String caseID = JOptionPane.showInputDialog(null, "Enter Case ID to Search (e.g., CASE01):", "Search Case", JOptionPane.QUESTION_MESSAGE);
    if (caseID != null && !caseID.trim().isEmpty()) {
        searchRecordByCrimeID(caseID.trim());
    }
});

        manageBtn.addActionListener(e -> showManageRecordsForm());
        logoutBtn.addActionListener(e -> {
            dispose();
            new PoliceLogin(); 
        });


      
newBtn.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        new SelectPublicRecordForm();
    }
});


    }
   

private void showManageRecordsForm() {
    rightPanel.removeAll();
    rightPanel.setLayout(new BorderLayout());
    
    JPanel managePanel = new JPanel(new BorderLayout());
    managePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    managePanel.setBackground(Color.WHITE);
  
    JLabel headerLabel = new JLabel("Manage Case Records");
    headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
    headerLabel.setForeground(new Color(0, 102, 204));
    headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
    managePanel.add(headerLabel, BorderLayout.NORTH);
   
    JPanel searchPanel = new JPanel();
    searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.X_AXIS));
    searchPanel.setBackground(Color.WHITE);
    searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JLabel searchLabel = new JLabel("Enter Case ID:");
    searchLabel.setFont(new Font("Arial", Font.BOLD, 16));
    
    JTextField searchField = new JTextField(15);
    searchField.setFont(new Font("Arial", Font.PLAIN, 16));
    searchField.setMaximumSize(new Dimension(200, 30));
    
    JButton searchButton = new JButton("Search");
    searchButton.setFont(new Font("Arial", Font.BOLD, 14));
    searchButton.setBackground(new Color(0, 102, 204));
    searchButton.setForeground(Color.WHITE);
    searchButton.setPreferredSize(new Dimension(100, 30));
    
    searchPanel.add(Box.createHorizontalGlue());
    searchPanel.add(searchLabel);
    searchPanel.add(Box.createHorizontalStrut(10));
    searchPanel.add(searchField);
    searchPanel.add(Box.createHorizontalStrut(10));
    searchPanel.add(searchButton);
    searchPanel.add(Box.createHorizontalGlue());
    
    // Form panel (initially empty)
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new GridBagLayout());
    formPanel.setBackground(Color.WHITE);
    formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    
    JScrollPane formScrollPane = new JScrollPane(formPanel);
    formScrollPane.setVisible(false);
    formScrollPane.getViewport().setBackground(Color.WHITE);
    formScrollPane.setBorder(BorderFactory.createEmptyBorder());
    
    managePanel.add(searchPanel, BorderLayout.NORTH);
    managePanel.add(formScrollPane, BorderLayout.CENTER);
    
    rightPanel.add(managePanel);
    rightPanel.revalidate();
    rightPanel.repaint();
    
    // Search button action
    searchButton.addActionListener(e -> {
        String caseId = searchField.getText().trim().toUpperCase();
        if (!caseId.isEmpty()) {
            loadCaseForEditing(caseId, formPanel, formScrollPane);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Please enter a Case ID", 
                "Error", 
                JOptionPane.WARNING_MESSAGE);
        }
    });
}



private void loadCaseForEditing(String caseId, JPanel formPanel, JScrollPane formScrollPane) {
    formPanel.removeAll();
    formPanel.setLayout(new GridBagLayout());
    
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 15, 10, 15);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    try {
        Map<String, String> caseData = getCaseData(caseId);
        
        if (caseData != null) {
            JLabel caseHeader = new JLabel("Editing Case: " + caseId);
            caseHeader.setFont(new Font("Arial", Font.BOLD, 20));
            caseHeader.setForeground(new Color(0, 102, 204));
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            formPanel.add(caseHeader, gbc);
            gbc.gridwidth = 1;
            gbc.gridy++;

            String[] labels = {"Name:", "Date of Birth:", "Age:", "Crime Description:", 
                             "Evidence:", "Crime Place:", "Crime Date:", 
                             "Officer Assigned:", "Case Status:"};
            
            String[] dbColumns = {"name", "dob", "age", "crime", "evidence", 
                                "crime_place", "crime_date", "officer_assigned", "case_status"};
            
            JComponent[] fields = new JComponent[labels.length];
            
            for (int i = 0; i < labels.length; i++) {
                // Label
                JLabel label = new JLabel(labels[i]);
                label.setFont(new Font("Arial", Font.BOLD, 14));
                gbc.gridx = 0;
                gbc.gridy++;
                formPanel.add(label, gbc);
                
                // Field
                String value = caseData.get(dbColumns[i]);
                if (labels[i].equals("Case Status:")) {
                    JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Open", "Under Investigation", "Closed"});
                    statusCombo.setSelectedItem(value);
                    statusCombo.setFont(new Font("Arial", Font.PLAIN, 14));
                    fields[i] = statusCombo;
                } 
                else if (labels[i].equals("Crime Description:") || labels[i].equals("Evidence:")) {
                    JTextArea textArea = new JTextArea(value, 3, 20);
                    textArea.setFont(new Font("Arial", Font.PLAIN, 14));
                    textArea.setLineWrap(true);
                    textArea.setWrapStyleWord(true);
                    fields[i] = new JScrollPane(textArea);
                }
                else if (labels[i].equals("Age:")) {
                    JTextField ageField = new JTextField(value);
                    ageField.setEditable(false);
                    ageField.setFont(new Font("Arial", Font.PLAIN, 14));
                    fields[i] = ageField;
                }
                else {
                    JTextField textField = new JTextField(value, 20);
                    textField.setFont(new Font("Arial", Font.PLAIN, 14));
                    fields[i] = textField;
                }
                
                gbc.gridx = 1;
                formPanel.add(fields[i], gbc);
            }
            
            JButton updateButton = new JButton("Update Record");
            updateButton.setFont(new Font("Arial", Font.BOLD, 16));
            updateButton.setBackground(new Color(0, 153, 51));
            updateButton.setForeground(Color.WHITE);
            updateButton.setPreferredSize(new Dimension(180, 40));
            
            updateButton.addActionListener(e -> {
                try {
                    updateCaseRecord(caseId, fields, dbColumns);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, 
                        "Error updating record: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            });
            
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            formPanel.add(Box.createVerticalStrut(20), gbc);
            gbc.gridy++;
            formPanel.add(updateButton, gbc);
            
            formScrollPane.setViewportView(formPanel);
            formScrollPane.setVisible(true);
        } 
        else {
            JOptionPane.showMessageDialog(this, 
                "No case found with ID: " + caseId, 
                "Not Found", 
                JOptionPane.WARNING_MESSAGE);
        }
    } 
    catch (SQLException e) {
        JOptionPane.showMessageDialog(this, 
            "Database error: " + e.getMessage(), 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    rightPanel.revalidate();
    rightPanel.repaint();
}

private Map<String, String> getCaseData(String caseId) throws SQLException {
    Map<String, String> caseData = new HashMap<>();
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password");
         PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM cases WHERE case_id = ?")) {
        
        pstmt.setString(1, caseId);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            caseData.put("name", rs.getString("name"));
            caseData.put("dob", rs.getString("dob"));
            caseData.put("age", rs.getString("age"));
            caseData.put("crime", rs.getString("crime"));
            caseData.put("evidence", rs.getString("evidence"));
            caseData.put("crime_place", rs.getString("crime_place"));
            caseData.put("crime_date", rs.getString("crime_date"));
            caseData.put("officer_assigned", rs.getString("officer_assigned"));
            caseData.put("case_status", rs.getString("case_status"));
            
            return caseData;
        }
    }
    return null;
}

private void updateCaseRecord(String caseId, JComponent[] fields, String[] dbColumns) throws SQLException {
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password")) {
        String sql = "UPDATE cases SET name=?, dob=?, age=?, crime=?, evidence=?, " +
                    "crime_place=?, crime_date=?, officer_assigned=?, case_status=? " +
                    "WHERE case_id=?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < fields.length; i++) {
                if (fields[i] instanceof JComboBox) {
                    pstmt.setString(i + 1, ((JComboBox<?>) fields[i]).getSelectedItem().toString());
                } 
                else if (fields[i] instanceof JScrollPane) {
                    pstmt.setString(i + 1, ((JTextArea) ((JScrollPane) fields[i]).getViewport().getView()).getText());
                } 
                else if (fields[i] instanceof JTextField) {
                    pstmt.setString(i + 1, ((JTextField) fields[i]).getText());
                }
            }
            pstmt.setString(10, caseId);
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Case updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}
   public void searchRecordByCrimeID(String crimeID) {
    rightPanel.removeAll();
    rightPanel.setLayout(new BorderLayout());
    
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBackground(Color.WHITE);
    formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 15, 10, 15);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password");
         PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM cases WHERE case_id = ?")) {
        
        pstmt.setString(1, crimeID);
        ResultSet rs = pstmt.executeQuery();

        if (rs.next()) {
            // Header
            JLabel header = new JLabel("Case Details - " + crimeID);
            header.setFont(new Font("Arial", Font.BOLD, 24));
            header.setForeground(new Color(0, 102, 204));
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            formPanel.add(header, gbc);
            gbc.gridwidth = 1;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.gridy++;

            // Field names and values
            String[] labels = {
                "Name:", "Date of Birth:", "Age:", "Crime Description:", 
                "Crime Place:", "Crime Date:", "Evidence:", 
                "Officer Assigned:", "Case Status:"
            };
            
            String[] values = {
                rs.getString("name"),
                rs.getString("dob"),
                String.valueOf(rs.getInt("age")),
                rs.getString("crime"),
                rs.getString("crime_place"),
                rs.getString("crime_date"),
                rs.getString("evidence"),
                rs.getString("officer_assigned"),
                rs.getString("case_status")
            };

            Font labelFont = new Font("Arial", Font.BOLD, 16);
            Font valueFont = new Font("Arial", Font.PLAIN, 16);
            
            for (int i = 0; i < labels.length; i++) {
                // Label
                JLabel label = new JLabel(labels[i]);
                label.setFont(labelFont);
                gbc.gridx = 0;
                gbc.gridy++;
                formPanel.add(label, gbc);
                
                JTextArea valueArea = new JTextArea(values[i]);
                valueArea.setFont(valueFont);
                valueArea.setEditable(false);
                valueArea.setLineWrap(true);
                valueArea.setWrapStyleWord(true);
                valueArea.setBackground(null);
                valueArea.setBorder(null);
                gbc.gridx = 1;
                formPanel.add(valueArea, gbc);
            }

            JButton backButton = new JButton("Back to Search");
            backButton.setFont(new Font("Arial", Font.PLAIN, 14));
            backButton.setBackground(new Color(0, 102, 204));
            backButton.setForeground(Color.WHITE);
            backButton.addActionListener(e -> {
                String newSearch = JOptionPane.showInputDialog(null, 
                    "Enter Case ID to Search (e.g., CASE01):", 
                    "Search Case", 
                    JOptionPane.QUESTION_MESSAGE);
                if (newSearch != null && !newSearch.trim().isEmpty()) {
                    searchRecordByCrimeID(newSearch.trim());
                }
            });
            
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            formPanel.add(Box.createVerticalStrut(20), gbc);
            gbc.gridy++;
            formPanel.add(backButton, gbc);
            
        } else {
            JLabel noResult = new JLabel("No record found for Case ID: " + crimeID);
            noResult.setFont(new Font("Arial", Font.BOLD, 18));
            noResult.setForeground(Color.RED);
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            formPanel.add(noResult, gbc);
            
            JButton tryAgainButton = new JButton("Try Another Search");
            tryAgainButton.setFont(new Font("Arial", Font.PLAIN, 14));
            tryAgainButton.setBackground(new Color(0, 102, 204));
            tryAgainButton.setForeground(Color.WHITE);
            tryAgainButton.addActionListener(e -> {
                String newSearch = JOptionPane.showInputDialog(null, 
                    "Enter Case ID to Search (e.g., CASE01):", 
                    "Search Case", 
                    JOptionPane.QUESTION_MESSAGE);
                if (newSearch != null && !newSearch.trim().isEmpty()) {
                    searchRecordByCrimeID(newSearch.trim());
                }
            });
            
            gbc.gridy++;
            formPanel.add(tryAgainButton, gbc);
        }
        
        rightPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
        
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "Database error occurred: " + e.getMessage(), 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
}

    private void showWeeklyRecords() {
        rightPanel.removeAll();

        String[] columns = {"Case ID", "Name", "Crime Date", "Crime Place", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(table);

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password");

            String query = "SELECT case_id, name, crime_date, crime_place, case_status " +
                           "FROM cases WHERE crime_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("case_id");
                String name = rs.getString("name");
                String date = rs.getString("crime_date");
                String place = rs.getString("crime_place");
                String status = rs.getString("case_status");

                model.addRow(new Object[]{id, name, date, place, status});
            }

            rs.close();
            stmt.close();
            conn.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching records: " + e.getMessage());
            e.printStackTrace();
        }

        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    private void showContent(String text) {
        rightPanel.removeAll();
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 24));
        rightPanel.add(label, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    private void showAddRecordForm() {
        rightPanel.removeAll();

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel headerLabel = new JLabel("Add a New Case");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        headerLabel.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(headerLabel, gbc);
        gbc.gridwidth = 1;

        Font labelFont = new Font("Arial", Font.PLAIN, 18);
        int row = 1;

        JLabel photoLabel = new JLabel("Photo:");
        photoLabel.setFont(labelFont);
        JLabel photoPreview = new JLabel();
        JButton uploadBtn = new JButton("Upload Photo");

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(photoLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(uploadBtn, gbc);
        gbc.gridx = 2;
        formPanel.add(photoPreview, gbc);
        row++;

        Font fieldFont = new Font("Arial", Font.PLAIN, 18);

        JTextField nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(300, 35));
        nameField.setFont(fieldFont);

        JTextField dobField = new JTextField();
        dobField.setPreferredSize(new Dimension(300, 35));
        dobField.setFont(fieldFont);

        JTextField ageField = new JTextField();
        ageField.setPreferredSize(new Dimension(20, 35));
        ageField.setFont(fieldFont);
        ageField.setEditable(false);

        JTextArea crimeField = new JTextArea(4, 30);
        crimeField.setFont(fieldFont);
        crimeField.setLineWrap(true);
        crimeField.setWrapStyleWord(true);

        JTextArea evidenceField = new JTextArea(4, 30);
        evidenceField.setFont(fieldFont);
        evidenceField.setLineWrap(true);
        evidenceField.setWrapStyleWord(true);

        JTextField placeField = new JTextField();
        placeField.setPreferredSize(new Dimension(300, 35));
        placeField.setFont(fieldFont);

        JTextField dateField = new JTextField();
        dateField.setPreferredSize(new Dimension(300, 35));
        dateField.setFont(fieldFont);

        JTextField officerField = new JTextField();
        officerField.setPreferredSize(new Dimension(300, 35));
        officerField.setFont(fieldFont);

        String[] statusOptions = {"Open", "Closed", "Under Investigation"};
        JComboBox<String> statusBox = new JComboBox<>(statusOptions);

        String[] labels = {"Name:", "DOB (YYYY-MM-DD):", "Age:", "Crime Done:", "Evidence:", "Crime Place:", "Crime Date:", "Officer Assigned:", "Case Status:"};
        Component[] fields = {
            nameField, dobField, ageField, new JScrollPane(crimeField),
            new JScrollPane(evidenceField), placeField, dateField,
            officerField, statusBox
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = row;
            JLabel label = new JLabel(labels[i]);
            label.setFont(labelFont);
            formPanel.add(label, gbc);

            gbc.gridx = 1;
            formPanel.add(fields[i], gbc);
            row++;
        }

        JButton submitBtn = new JButton("Submit Record");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 18));
        submitBtn.setBackground(new Color(0, 153, 51));
        submitBtn.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitBtn, gbc);

        rightPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();

        final File[] uploadedFile = new File[1];
        uploadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                uploadedFile[0] = chooser.getSelectedFile();
                ImageIcon icon = new ImageIcon(new ImageIcon(uploadedFile[0].getAbsolutePath()).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                photoPreview.setIcon(icon);
            }
        });

        submitBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String dob = dobField.getText();
                int age = calculateAge(dob);
                ageField.setText(String.valueOf(age));
                String crime = crimeField.getText();
                String evidence = evidenceField.getText();
                String place = placeField.getText();
                String date = dateField.getText();
                String officer = officerField.getText();
                String status = (String) statusBox.getSelectedItem();

                Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password");
                String caseID = generateCaseID(conn);

                String sql = "INSERT INTO cases (case_id, name, dob, age, crime, evidence, crime_place, crime_date, officer_assigned, case_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, caseID);
                ps.setString(2, name);
                ps.setString(3, dob);
                ps.setInt(4, age);
                ps.setString(5, crime);
                ps.setString(6, evidence);
                ps.setString(7, place);
                ps.setString(8, date);
                ps.setString(9, officer);
                ps.setString(10, status);

                ps.executeUpdate();
                conn.close();

                showSubmittedCaseDetails(caseID, name, dob, age, crime, evidence, place, date, officer, status, photoPreview.getIcon());
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error submitting record: " + ex.getMessage());
            }
        });
    }

    private void showSubmittedCaseDetails(String caseID, String name, String dob, int age, String crime, 
                                        String evidence, String place, String date, String officer, 
                                        String status, Icon photo) {
        rightPanel.removeAll();
        
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel successLabel = new JLabel("Case Submitted Successfully!");
        successLabel.setFont(new Font("Arial", Font.BOLD, 24));
        successLabel.setForeground(new Color(0, 153, 0));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        detailsPanel.add(successLabel, gbc);
        gbc.gridwidth = 1;

        JLabel caseIdLabel = new JLabel("Case ID:");
        caseIdLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JLabel caseIdValue = new JLabel(caseID);
        caseIdValue.setFont(new Font("Arial", Font.PLAIN, 18));

        gbc.gridx = 0; gbc.gridy = 1;
        detailsPanel.add(caseIdLabel, gbc);
        gbc.gridx = 1;
        detailsPanel.add(caseIdValue, gbc);

        addDetailRow(detailsPanel, gbc, 2, "Name:", name);
        addDetailRow(detailsPanel, gbc, 3, "Date of Birth:", dob);
        addDetailRow(detailsPanel, gbc, 4, "Age:", String.valueOf(age));
        addDetailRow(detailsPanel, gbc, 5, "Crime:", crime);
        addDetailRow(detailsPanel, gbc, 6, "Evidence:", evidence);
        addDetailRow(detailsPanel, gbc, 7, "Crime Place:", place);
        addDetailRow(detailsPanel, gbc, 8, "Crime Date:", date);
        addDetailRow(detailsPanel, gbc, 9, "Officer Assigned:", officer);
        addDetailRow(detailsPanel, gbc, 10, "Case Status:", status);

        if (photo != null) {
            gbc.gridx = 0; gbc.gridy = 11;
            detailsPanel.add(new JLabel("Photo:"), gbc);
            gbc.gridx = 1;
            detailsPanel.add(new JLabel(photo), gbc);
        }

        JButton newCaseBtn = new JButton("Create Another Case");
        newCaseBtn.setFont(new Font("Arial", Font.BOLD, 16));
        newCaseBtn.setBackground(new Color(0, 102, 204));
        newCaseBtn.setForeground(Color.WHITE);
        newCaseBtn.addActionListener(e -> showAddRecordForm());
        
        gbc.gridx = 0;
        gbc.gridy = 12;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        detailsPanel.add(newCaseBtn, gbc);

        rightPanel.add(new JScrollPane(detailsPanel), BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 18));
        
        JTextArea valueComp = new JTextArea(value);
        valueComp.setFont(new Font("Arial", Font.PLAIN, 18));
        valueComp.setEditable(false);
        valueComp.setLineWrap(true);
        valueComp.setWrapStyleWord(true);
        valueComp.setBackground(null);
        valueComp.setBorder(null);

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(labelComp, gbc);
        gbc.gridx = 1;
        panel.add(valueComp, gbc);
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

    private int calculateAge(String dob) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date birthDate = sdf.parse(dob);
            Calendar now = Calendar.getInstance();
            Calendar birth = Calendar.getInstance();
            birth.setTime(birthDate);

            int age = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR);

            if (now.get(Calendar.MONTH) < birth.get(Calendar.MONTH) || 
                (now.get(Calendar.MONTH) == birth.get(Calendar.MONTH) && 
                now.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH))) {
                age--;
            }
            return age;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PoliceDashboard("Officer123");
        });
    }
}

