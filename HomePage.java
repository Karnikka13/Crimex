import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HomePage extends JFrame {

    public HomePage() {
        setTitle("Crime Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Fullscreen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ImageIcon bgIcon = new ImageIcon("java_bg_1.png");
        Image bgImage = bgIcon.getImage();

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); 

        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(new Color(0, 0, 0, 120)); 
        loginPanel.setBorder(BorderFactory.createEmptyBorder(50, 80, 50, 80));

        JLabel title = new JLabel("Crime Management System");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton policeLoginBtn = new JButton("Police Login");
        JButton publicLoginBtn = new JButton("Public Login");

        Font buttonFont = new Font("Arial", Font.PLAIN, 20);
        policeLoginBtn.setFont(buttonFont);
        publicLoginBtn.setFont(buttonFont);
        policeLoginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        publicLoginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        policeLoginBtn.setMaximumSize(new Dimension(220, 45));
        publicLoginBtn.setMaximumSize(new Dimension(220, 45));

        loginPanel.add(title);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        loginPanel.add(policeLoginBtn);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        loginPanel.add(publicLoginBtn);

        backgroundPanel.add(loginPanel); 

        setContentPane(backgroundPanel);

        policeLoginBtn.addActionListener(e -> {
            dispose();
            new PoliceLogin();
        });

        publicLoginBtn.addActionListener(e -> {
            dispose();
            new PublicLogin();
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new HomePage();
    }
}
