package hostel;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {
    JTextField user;
    JPasswordField pass;

    public Login() {
        setTitle("Admin Login");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(0, 102, 204));

        JLabel head = new JLabel("Admin Login");
        head.setFont(new Font("Verdana", Font.BOLD, 28));
        head.setForeground(Color.WHITE);
        head.setBounds(160, 40, 300, 40);
        add(head);

        JLabel u = new JLabel("Username:");
        u.setForeground(Color.WHITE);
        u.setBounds(120, 120, 100, 25);
        add(u);
        user = new JTextField();
        user.setBounds(220, 120, 150, 25);
        add(user);

        JLabel p = new JLabel("Password:");
        p.setForeground(Color.WHITE);
        p.setBounds(120, 160, 100, 25);
        add(p);
        pass = new JPasswordField();
        pass.setBounds(220, 160, 150, 25);
        add(pass);

        JButton login = new JButton("LOGIN");
        login.setBounds(200, 210, 100, 30);
        login.setBackground(Color.WHITE);
        login.setForeground(new Color(0, 102, 204));
        add(login);

        login.addActionListener(e -> login());
        setVisible(true);
    }

    void login() {
        try {
            Connection con = DBConnection.getConnection();
            if(con == null){ JOptionPane.showMessageDialog(this, "Database not available. Try again later."); return; }
            try(PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM admin WHERE username=? AND password=?")){
                ps.setString(1, user.getText().trim());
                ps.setString(2, new String(pass.getPassword()));
                try(ResultSet rs = ps.executeQuery()){
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Welcome Admin!");
                        dispose();
                        new Dashboard();
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid credentials");
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unexpected error. Please try again.");
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}

