package hostel;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class StudentComplaint extends JFrame {
    JTextArea text;
    int sid;

    public StudentComplaint(int id){
        sid = id;
        setTitle("Register Complaint - Student " + sid);
        setSize(450, 350); // Better compact size
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel head = new JLabel("Register Complaint");
        head.setFont(new Font("Arial", Font.BOLD, 18));
        head.setBounds(120, 20, 250, 25);
        add(head);

        JLabel infoLabel = new JLabel("Student ID: " + sid);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setBounds(120, 45, 200, 20);
        add(infoLabel);

        text = new JTextArea();
        text.setFont(new Font("Arial", Font.PLAIN, 14));
        text.setLineWrap(true);
        text.setWrapStyleWord(true);

        JScrollPane sp = new JScrollPane(text);
        sp.setBounds(50, 80, 350, 120); // Adjusted size
        sp.setBorder(BorderFactory.createTitledBorder("Complaint Description"));
        add(sp);

        JButton sub = new JButton("SUBMIT COMPLAINT");
        sub.setBounds(125, 220, 200, 35); // Centered button
        sub.setBackground(new Color(0, 102, 204));
        sub.setForeground(Color.WHITE);
        sub.setFont(new Font("Arial", Font.BOLD, 14));
        add(sub);

        sub.addActionListener(e -> submit());
        setVisible(true);
    }

    void submit(){
        String description = text.getText().trim();
        if(description.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please enter a description.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO complaints(student_id, description, status, created_on) VALUES(?, ?, 'Open', ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, sid);
            ps.setString(2, description);
            ps.setDate(3, Date.valueOf(LocalDate.now()));

            int rows = ps.executeUpdate();

            if(rows > 0) {
                JOptionPane.showMessageDialog(this, "Complaint submitted successfully!");
                text.setText("");
            }
        } catch(Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}