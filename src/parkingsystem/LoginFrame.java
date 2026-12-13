package parkingsystem;

import javax.swing.*;
import java.awt.*;

/**
 * Application Entry Point — Login screen for Chandigarh Parking Booking System.
 */
public class LoginFrame extends javax.swing.JFrame {

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Chandigarh Parking System - Login");
    }

    private void initComponents() {
        JPanel mainPanel   = new JPanel(new BorderLayout());
        JPanel headerPanel = new JPanel();
        JPanel formPanel   = new JPanel(new GridBagLayout());
        JPanel southPanel  = new JPanel(new BorderLayout());
        JPanel btnPanel    = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Header
        headerPanel.setBackground(new Color(25, 118, 210));
        JLabel titleLbl = new JLabel("Chandigarh Parking Booking System");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        headerPanel.add(titleLbl);

        // Input fields
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);

        JTextField     emailField = new JTextField();
        JPasswordField pwdField   = new JPasswordField();
        emailField.setFont(fieldFont);
        pwdField.setFont(fieldFont);
        emailField.setPreferredSize(new Dimension(260, 32));
        pwdField.setPreferredSize(new Dimension(260, 32));

        GridBagConstraints lblGbc = new GridBagConstraints();
        lblGbc.anchor = GridBagConstraints.WEST;
        lblGbc.insets = new Insets(14, 40, 14, 10);

        GridBagConstraints fldGbc = new GridBagConstraints();
        fldGbc.anchor  = GridBagConstraints.WEST;
        fldGbc.insets  = new Insets(14, 0, 14, 40);
        fldGbc.fill    = GridBagConstraints.HORIZONTAL;
        fldGbc.weightx = 1.0;

        JLabel emailLbl = new JLabel("Email:");
        JLabel pwdLbl   = new JLabel("Password:");
        emailLbl.setFont(labelFont);
        pwdLbl.setFont(labelFont);

        lblGbc.gridx = 0; lblGbc.gridy = 0; formPanel.add(emailLbl,   lblGbc);
        fldGbc.gridx = 1; fldGbc.gridy = 0; formPanel.add(emailField, fldGbc);
        lblGbc.gridx = 0; lblGbc.gridy = 1; formPanel.add(pwdLbl,     lblGbc);
        fldGbc.gridx = 1; fldGbc.gridy = 1; formPanel.add(pwdField,   fldGbc);
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));

        // Buttons
        JButton loginBtn    = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(25, 118, 210));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(120, 38));

        registerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        registerBtn.setPreferredSize(new Dimension(120, 38));

        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        // Demo account tip
        JLabel demoHint = new JLabel("Demo Login: satwik@chd.in  |  Password: 1234", SwingConstants.CENTER);
        demoHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        demoHint.setForeground(new Color(100, 116, 139));
        demoHint.setBorder(BorderFactory.createEmptyBorder(4, 10, 14, 10));

        southPanel.add(btnPanel, BorderLayout.CENTER);
        southPanel.add(demoHint, BorderLayout.SOUTH);

        // Login action
        loginBtn.addActionListener(e -> {
            String email    = emailField.getText().trim();
            String password = new String(pwdField.getPassword()).trim();

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            User user = new UserDAO().loginUser(email, password);
            if (user != null) {
                new MainFrame(user).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password!",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        pwdField.addActionListener(e -> loginBtn.doClick());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel,   BorderLayout.CENTER);
        mainPanel.add(southPanel,  BorderLayout.SOUTH);

        setContentPane(mainPanel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 360);
        setResizable(false);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
