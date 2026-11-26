package menu;

import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Java Swing Login & Registration window for the
 * Secure Digital Evidence & Investigation Management System.
 */
public class LoginFrame extends JFrame {

    private final AppState state;
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame(AppState state) {
        this.state = state;
        setTitle("Java_Forenx - Secure Digital Evidence System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        root.setBackground(new Color(245, 247, 250));

        // ── Header ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        JLabel title = new JLabel("Secure Digital Evidence System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(25, 42, 86));
        JLabel subtitle = new JLabel("Authentication & Role-Based Access Portal", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 110, 125));
        header.add(title);
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        // ── Form Card ────────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 230)),
                new EmptyBorder(18, 20, 18, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        card.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        card.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        card.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        statusLabel.setForeground(new Color(190, 40, 40));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        card.add(statusLabel, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(39, 93, 173));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridy = 3;
        card.add(loginBtn, gbc);

        // Demo hint
        JTextArea demoInfo = new JTextArea(
                "Demo Accounts:\n" +
                "  Admin      : admin@system.com / admin123\n" +
                "  Investigator: inv@system.com / inv123\n" +
                "  Forensic   : forensic@system.com / for123");
        demoInfo.setEditable(false);
        demoInfo.setFont(new Font("Monospaced", Font.PLAIN, 11));
        demoInfo.setBackground(new Color(245, 247, 250));
        demoInfo.setBorder(new EmptyBorder(8, 8, 8, 8));
        gbc.gridy = 4;
        card.add(demoInfo, gbc);

        root.add(card, BorderLayout.CENTER);

        // ── Bottom Registration Actions ──────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        footer.setOpaque(false);

        JButton regUserBtn = new JButton("Register User");
        regUserBtn.addActionListener(e -> openRegisterUserDialog());

        JButton regAdminBtn = new JButton("Register Admin");
        regAdminBtn.addActionListener(e -> openRegisterAdminDialog());

        footer.add(regUserBtn);
        footer.add(regAdminBtn);
        root.add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
        setContentPane(root);
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        User user = state.login.authenticate(email, pass);
        if (user == null) {
            state.logAudit(email, "GUI Login attempt", "FAILED");
            statusLabel.setText("Invalid email or password.");
            return;
        }

        state.logAudit(user.getEmail(), "Logged in via Swing GUI (" + user.getRole() + ")", "SUCCESS");
        dispose();
        new DashboardFrame(state, user).setVisible(true);
    }

    private void openRegisterUserDialog() {
        JTextField nameField = new JTextField(18);
        JTextField mailField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);
        JPasswordField confirmField = new JPasswordField(18);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{
                User.ROLE_INVESTIGATOR, User.ROLE_FORENSIC_EXPERT
        });

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(mailField);
        panel.add(new JLabel("Password (min 6 chars):"));
        panel.add(passField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmField);
        panel.add(new JLabel("Role:"));
        panel.add(roleBox);

        int res = JOptionPane.showConfirmDialog(this, panel, "Register New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String mail = mailField.getText().trim();
        String pass = new String(passField.getPassword());
        String conf = new String(confirmField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (!pass.equals(conf)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User created = state.register.registerUser(name, mail, pass, role);
        if (created == null) {
            JOptionPane.showMessageDialog(this,
                    "Registration failed. Check name, valid unique email, and password (min 6 chars).",
                    "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        state.logAudit(created.getEmail(), "Registered new " + role + " via Swing GUI", "SUCCESS");
        JOptionPane.showMessageDialog(this,
                "Registered successfully!\nUser ID: " + created.getUserId() + "\nRole: " + created.getRole(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openRegisterAdminDialog() {
        JTextField authEmailField = new JTextField(18);
        JPasswordField authPassField = new JPasswordField(18);
        JTextField nameField = new JTextField(18);
        JTextField mailField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);
        JPasswordField confirmField = new JPasswordField(18);

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.add(new JLabel("Existing Admin Email:"));
        panel.add(authEmailField);
        panel.add(new JLabel("Existing Admin Password:"));
        panel.add(authPassField);
        panel.add(new JLabel("New Admin Name:"));
        panel.add(nameField);
        panel.add(new JLabel("New Admin Email:"));
        panel.add(mailField);
        panel.add(new JLabel("New Password (min 6):"));
        panel.add(passField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmField);

        int res = JOptionPane.showConfirmDialog(this, panel, "Register Admin (Authorisation Required)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        User authorizer = state.login.authenticate(
                authEmailField.getText().trim(),
                new String(authPassField.getPassword()));

        if (authorizer == null || !User.ROLE_ADMIN.equalsIgnoreCase(authorizer.getRole())) {
            state.logAudit(authEmailField.getText().trim(), "Admin registration authorization", "DENIED");
            JOptionPane.showMessageDialog(this, "Existing Admin authorisation failed.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String pass = new String(passField.getPassword());
        String conf = new String(confirmField.getPassword());
        if (!pass.equals(conf)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User created = state.register.registerUser(
                nameField.getText().trim(),
                mailField.getText().trim(),
                pass,
                User.ROLE_ADMIN);

        if (created == null) {
            JOptionPane.showMessageDialog(this, "Admin registration failed. Check fields and duplicate email.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        state.logAudit(authorizer.getEmail(), "Authorised new Admin: " + created.getEmail(), "SUCCESS");
        JOptionPane.showMessageDialog(this, "Admin registered! User ID: " + created.getUserId(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
