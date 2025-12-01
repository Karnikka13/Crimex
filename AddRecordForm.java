import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class AddRecordForm extends JFrame {

    public AddRecordForm() {
        setTitle("Add Record");
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel photoLabel = new JLabel("Photo:");
        JLabel photoPreview = new JLabel();
        JButton uploadBtn = new JButton("Upload Photo");

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(photoLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(uploadBtn, gbc);
        gbc.gridx = 2;
        formPanel.add(photoPreview, gbc);

        JTextField nameField = new JTextField(20);
        JTextField dobField = new JTextField(20);
        JTextField ageField = new JTextField(5);
        JTextArea crimeField = new JTextArea(3, 20);
        JTextArea evidenceField = new JTextArea(3, 20);
        String[] statusOptions = {"Open", "Closed", "Under Investigation"};
        JComboBox<String> statusBox = new JComboBox<>(statusOptions);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("DOB (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        formPanel.add(dobField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        formPanel.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Crime Done:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(crimeField), gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Evidence:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(evidenceField), gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Case Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusBox, gbc);

        JButton submitBtn = new JButton("Submit Record");
        gbc.gridx = 1; gbc.gridy = 7;
        formPanel.add(submitBtn, gbc);

        add(new JScrollPane(formPanel));

        uploadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                ImageIcon icon = new ImageIcon(new ImageIcon(file.getAbsolutePath()).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                photoPreview.setIcon(icon);
            }
        });

        submitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Record submitted. Case ID auto-generated in DB.");
        });

        setVisible(true);
    }
}
