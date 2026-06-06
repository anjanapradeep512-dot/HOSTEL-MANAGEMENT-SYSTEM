package hostel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentRegistration extends JFrame {
    JTextField nameField, deptField, contactField;
    JButton registerBtn, clearBtn;
    JTable table;
    DefaultTableModel model;

    public StudentRegistration() {
        setTitle("Student Registration");
        setSize(900, 500); // Increased size for better layout
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255)); // Light blue background

        setupUI();
        loadStudents(); // show existing students on startup
        setVisible(true);
    }

    private void setupUI() {
        // --- Header ---
        JLabel header = new JLabel("Student Registration", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(0, 102, 204));
        header.setBounds(300, 10, 300, 30);
        add(header);

        // --- Input form Panel ---
        JPanel formPanel = new JPanel();
        formPanel.setLayout(null);
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));
        formPanel.setBounds(20, 50, 250, 200);
        add(formPanel);

        // Name field
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 30, 80, 25);
        formPanel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(80, 30, 150, 25);
        formPanel.add(nameField);

        // Department field
        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setBounds(20, 70, 80, 25);
        formPanel.add(deptLabel);

        deptField = new JTextField();
        deptField.setBounds(80, 70, 150, 25);
        formPanel.add(deptField);

        // Contact field
        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setBounds(20, 110, 80, 25);
        formPanel.add(contactLabel);

        contactField = new JTextField();
        contactField.setBounds(80, 110, 150, 25);
        formPanel.add(contactField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBounds(20, 150, 210, 40);
        buttonPanel.setBackground(Color.WHITE);
        formPanel.add(buttonPanel);

        registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(34, 197, 94)); // Green
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> registerStudent());

        clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(148, 163, 184)); // Gray
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(e -> clearFields());

        buttonPanel.add(registerBtn);
        buttonPanel.add(clearBtn);

        // --- Table to show all students ---
        JLabel tableLabel = new JLabel("Registered Students");
        tableLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableLabel.setBounds(300, 50, 200, 25);
        add(tableLabel);

        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Department");
        model.addColumn("Contact");
        model.addColumn("Room No");

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setDefaultEditor(Object.class, null); // Make table non-editable

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(300, 80, 550, 300);
        add(scrollPane);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.setBounds(300, 390, 120, 30);
        refreshBtn.addActionListener(e -> loadStudents());
        add(refreshBtn);
    }

    // --- Add new student ---
    void registerStudent() {
        String name = nameField.getText().trim();
        String dept = deptField.getText().trim();
        String contact = contactField.getText().trim();

        // Input validation
        if (name.isEmpty() || dept.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields!",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Contact validation (basic)
        if (!contact.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "Contact should contain only numbers!",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this,
                        "Database connection failed!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if contact already exists
            String checkSql = "SELECT COUNT(*) FROM students WHERE contact = ?";
            try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {
                checkPs.setString(1, contact);
                ResultSet rs = checkPs.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Contact number already registered!",
                            "Duplicate Entry",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // Insert new student
            String insertSql = "INSERT INTO students(name, department, contact) VALUES(?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, dept);
                ps.setString(3, contact);

                int affectedRows = ps.executeUpdate();

                if (affectedRows > 0) {
                    // Get the generated student ID
                    ResultSet generatedKeys = ps.getGeneratedKeys();
                    int studentId = 0;
                    if (generatedKeys.next()) {
                        studentId = generatedKeys.getInt(1);
                    }

                    JOptionPane.showMessageDialog(this,
                            "Student Registered Successfully!\nStudent ID: " + studentId,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Refresh table and clear fields
                    loadStudents();
                    clearFields();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Unexpected error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Clear input fields ---
    private void clearFields() {
        nameField.setText("");
        deptField.setText("");
        contactField.setText("");
        nameField.requestFocus(); // Set focus to name field
    }

    // --- Load all students from database ---
    void loadStudents() {
        model.setRowCount(0); // clear old data
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            String sql = "SELECT * FROM students ORDER BY student_id";
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    model.addRow(new Object[]{
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("department"),
                            rs.getString("contact"),
                            rs.getInt("room_no") == 0 ? "Not Allocated" : rs.getInt("room_no")
                    });
                }

                // Update window title with count
                setTitle("Student Registration - " + rowCount + " Students");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading students: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Set system look and feel for better appearance
        try {
           // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new StudentRegistration());
    }
}