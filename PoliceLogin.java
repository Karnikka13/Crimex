import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.*;

public class PoliceLogin extends JFrame {

    public PoliceLogin() {
        setTitle("Police Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Fullscreen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        ImageIcon bgIcon = new ImageIcon("java_bg_1.png"); 
        Image scaledImage = bgIcon.getImage().getScaledInstance(
                Toolkit.getDefaultToolkit().getScreenSize().width,
                Toolkit.getDefaultToolkit().getScreenSize().height,
                Image.SCALE_SMOOTH);
        JLabel backgroundLabel = new JLabel(new ImageIcon(scaledImage));
        backgroundLabel.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        JButton backBtn = new JButton("← Back");
        styleButton(backBtn);
        topPanel.add(backBtn);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(70, 70, 70, 230)); 
        loginPanel.setBorder(BorderFactory.createLineBorder(Color.CYAN, 3)); 
        loginPanel.setPreferredSize(new Dimension(400, 300)); 
        loginPanel.setOpaque(true); 

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Police Login");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        loginPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        userLabel.setForeground(Color.WHITE);
        loginPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        JTextField userField = new JTextField();
        userField.setPreferredSize(new Dimension(220, 35));
        userField.setFont(new Font("Arial", Font.PLAIN, 18));
        userField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        loginPanel.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        passLabel.setForeground(Color.WHITE);
        loginPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        JPasswordField passField = new JPasswordField();
        passField.setPreferredSize(new Dimension(220, 35));
        passField.setFont(new Font("Arial", Font.PLAIN, 18));
        passField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        loginPanel.add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginBtn = new JButton("Login");
        styleButton(loginBtn);
        loginPanel.add(loginBtn, gbc);

        centerPanel.add(loginPanel);

        // === Add panels to backgroundLabel ===
        backgroundLabel.add(topPanel, BorderLayout.NORTH);
        backgroundLabel.add(centerPanel, BorderLayout.CENTER);
        setContentPane(backgroundLabel);

        setVisible(true);

        // === Actions ===
        backBtn.addActionListener(e -> {
            dispose();
            new HomePage(); // Your home page class
        });

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            performLogin(username, password);
        });
        
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        button.setPreferredSize(new Dimension(150, 35));
    }

    private void performLogin(String username, String password) {
    try {
        Connection conn = DBConnection.getConnection();
        String query = "SELECT * FROM police_users WHERE username=? AND password=?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, username);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            String email = rs.getString("email"); 
            String otp = String.format("%04d", new Random().nextInt(10000)); // 4-digit code

            boolean sent = sendOTPEmail1(email, otp);
            if (sent) {
                String inputCode = JOptionPane.showInputDialog(this, "Enter the 4-digit OTP sent to your email:");
                if (inputCode != null && inputCode.equals(otp)) {
                    JOptionPane.showMessageDialog(this, "Login verified successfully.");
                    dispose();
                    new PoliceDashboard(username);
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect OTP.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed to send OTP email.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }

        conn.close();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error connecting to database.");
    }
}

private boolean sendOTPEmail1(String recipientEmail, String otp) {
    final String fromEmail = "karnikka.rs10a@gmail.com";
    final String password = "aemw rrlj bdpv tgpv";     

    Properties props = new Properties();
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.host", "smtp.gmail.com");
    props.put("mail.smtp.port", "587");

    Session session = Session.getInstance(props, new Authenticator() {
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(fromEmail, password);
        }
    });

    try {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
        message.setSubject("Your Police Login OTP");
        message.setText("Dear Officer,\n\nYour OTP for login is: " + otp + "\n\nPlease enter this to access your dashboard.\n\nRegards,\nSecurity Team");

        Transport.send(message);
        return true;
    } catch (MessagingException e) {
        e.printStackTrace();
        return false;
    }
}

    public static void main(String[] args) {
        new PoliceLogin();
    }
}



         

    

