import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SelectPublicRecordForm extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JButton selectButton;

    public SelectPublicRecordForm() {
        setTitle("Select Public Record");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        selectButton = new JButton("Create Case from Selected Record");
        selectButton.setFont(new Font("Arial", Font.BOLD, 16));
        selectButton.setBackground(new Color(0, 153, 204));
        selectButton.setForeground(Color.WHITE);
        selectButton.setFocusPainted(false);
        selectButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        add(scrollPane, BorderLayout.CENTER);
        add(selectButton, BorderLayout.SOUTH);

        loadPublicRecords();  // Load database records into table

        selectButton.addActionListener(e -> openAddCaseFormFromSelection());

        setVisible(true);
    }

    private void loadPublicRecords() {
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/police_db", "root", "password")) {
        String sql = "SELECT id, crime_done, crime_place, crime_date, name FROM public_login_records";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Clear previous columns/rows if any
            model.setRowCount(0);
            model.setColumnCount(0);

            // Add column names
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnLabel(i));
            }

            // Add rows
            while (rs.next()) {
                Object[] rowData = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    rowData[i] = rs.getObject(i + 1);
                }
                model.addRow(rowData);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private void openAddCaseFormFromSelection() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String crimeDone = model.getValueAt(selectedRow, 1).toString();
        String crimePlace = model.getValueAt(selectedRow, 2).toString();
        String crimeDate = model.getValueAt(selectedRow, 3).toString();
        String evidence = model.getValueAt(selectedRow, 4).toString();

        // Open AddCaseForm with selected record
        new AddCaseForm(crimeDone, crimePlace, crimeDate, evidence);

        dispose();  // Close this form
    }
}
