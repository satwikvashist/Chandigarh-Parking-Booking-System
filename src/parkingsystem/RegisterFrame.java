package parkingsystem;

import javax.swing.*;
import java.awt.*;

/**
 * Registration screen – fixed field sizing.
 */
public class RegisterFrame extends javax.swing.JFrame {

    public RegisterFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Register - Chandigarh Parking System");
    }

    private void initComponents() {
        JPanel mainPanel   = new JPanel(new BorderLayout());
        JPanel headerPanel = new JPanel();
        JPanel formPanel   = new JPanel(new GridBagLayout());
        JPanel btnPanel    = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));

        // Header
        headerPanel.setBackground(new Color(56, 142, 60));
        JLabel titleLbl = new JLabel("Create a New Account");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        headerPanel.add(titleLbl);

        // Fields
        Font fieldFont  = new Font("Segoe UI", Font.PLAIN, 14);
        Font labelFont  = new Font("Segoe UI", Font.PLAIN, 14);

        JTextField  nameField  = new JTextField();
        JTextField  emailField = new JTextField();
        JTextField  phoneField = new JTextField();
        JPasswordField pwdField    = new JPasswordField();
        JPasswordField confirmPwd  = new JPasswordField();

        JComponent[] fields = {nameField, emailField, phoneField, pwdField, confirmPwd};
        String[]     labels = {"Full Name:", "Email:", "Phone:", "Password:", "Confirm Password:"};

        for (JComponent f : fields) {
            f.setFont(fieldFont);
            f.setPreferredSize(new Dimension(260, 32));
        }

        // GridBag constraints
        GridBagConstraints lblGbc = new GridBagConstraints();
        lblGbc.anchor  = GridBagConstraints.WEST;
        lblGbc.insets  = new Insets(10, 30, 10, 10);
        lblGbc.gridx   = 0;
        lblGbc.fill    = GridBagConstraints.NONE;

        GridBagConstraints fldGbc = new GridBagConstraints();
        fldGbc.anchor  = GridBagConstraints.WEST;
        fldGbc.insets  = new Insets(10, 0, 10, 30);
        fldGbc.gridx   = 1;
        fldGbc.fill    = GridBagConstraints.HORIZONTAL;
        fldGbc.weightx = 1.0;

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(labelFont);
            lblGbc.gridy = i;
            fldGbc.gridy = i;
            formPanel.add(lbl,      lblGbc);
            formPanel.add(fields[i], fldGbc);
        }
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        // Buttons
        JButton registerBtn = new JButton("Register");
        JButton backBtn     = new JButton("Back to Login");

        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setBackground(new Color(56, 142, 60));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setPreferredSize(new Dimension(130, 38));

        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backBtn.setPreferredSize(new Dimension(140, 38));

        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Actions
        registerBtn.addActionListener(e -> {
            String name    = nameField.getText().trim();
            String email   = emailField.getText().trim();
            String phone   = phoneField.getText().trim();
            String pwd     = new String(pwdField.getPassword()).trim();
            String confirm = new String(confirmPwd.getPassword()).trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Warning",
                    JOptionPane.WARNING_MESSAGE); return;
            }
            if (!pwd.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error",
                    JOptionPane.ERROR_MESSAGE); return;
            }
            if (!email.matches("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$")) {
                JOptionPane.showMessageDialog(this, "Enter a valid email address.", "Error",
                    JOptionPane.ERROR_MESSAGE); return;
            }
            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "Enter a valid 10-digit mobile number.", "Error",
                    JOptionPane.ERROR_MESSAGE); return;
            }

            User user = new User();
            user.setFullName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPassword(pwd);

            int id = new UserDAO().registerUser(user);
            if (id > 0) {
                JOptionPane.showMessageDialog(this,
                    "Registration successful! Please login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel,   BorderLayout.CENTER);
        mainPanel.add(btnPanel,    BorderLayout.SOUTH);

        setContentPane(mainPanel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 460);
        setResizable(false);
    }
}
