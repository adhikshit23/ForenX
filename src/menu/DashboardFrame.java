package menu;

import models.User;
import security.AccessControl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Main Java Swing Desktop Dashboard for the
 * Secure Digital Evidence & Investigation Management System.
 * Uses CardLayout for page navigation and JTable/JFileChooser for operations.
 */
public class DashboardFrame extends JFrame {

    private final AppState state;
    private final User currentUser;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Table models for live refresh
    private DefaultTableModel casesModel;
    private DefaultTableModel evidenceModel;
    private DefaultTableModel custodyModel;
    private DefaultTableModel usersModel;
    private DefaultTableModel auditModel;

    // Dashboard stat labels
    private JLabel statUsersVal;
    private JLabel statCasesVal;
    private JLabel statEvidenceVal;
    private JLabel statCustodyVal;
    private JLabel statAuditVal;

    // Report text area
    private JTextArea reportArea;

    public DashboardFrame(AppState state, User currentUser) {
        this.state = state;
        this.currentUser = currentUser;

        setTitle("Java_Forenx - Secure Digital Evidence System [" + currentUser.getRole() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        initUI();
        refreshAllTables();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        // Build all cards
        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createCasesPanel(), "CASES");
        contentPanel.add(createEvidencePanel(), "EVIDENCE");
        contentPanel.add(createCustodyPanel(), "CUSTODY");
        contentPanel.add(createUsersPanel(), "USERS");
        contentPanel.add(createAuditPanel(), "AUDIT");
        contentPanel.add(createReportsPanel(), "REPORTS");

        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
        cardLayout.show(contentPanel, "DASHBOARD");
    }

    // ── Sidebar Navigation ───────────────────────────────────────────────

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(24, 34, 56));
        sidebar.setBorder(new EmptyBorder(16, 14, 16, 14));

        JLabel brand = new JLabel("JAVA_FORENX");
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userInfo = new JLabel("<html><b>" + currentUser.getName() + "</b><br/>"
                + "<span style='color:#9fb3c8'>" + currentUser.getRole() + "</span></html>");
        userInfo.setForeground(new Color(220, 230, 242));
        userInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        userInfo.setBorder(new EmptyBorder(8, 0, 18, 0));

        sidebar.add(brand);
        sidebar.add(userInfo);

        addNavButton(sidebar, "Dashboard", "DASHBOARD", AccessControl.VIEW_DASHBOARD);
        addNavButton(sidebar, "Investigation Cases", "CASES", AccessControl.VIEW_CASES);
        addNavButton(sidebar, "Digital Evidence", "EVIDENCE", AccessControl.VIEW_EVIDENCE);
        addNavButton(sidebar, "Chain of Custody", "CUSTODY", AccessControl.VIEW_EVIDENCE);
        addNavButton(sidebar, "Users & Permissions", "USERS", AccessControl.MANAGE_USERS);
        addNavButton(sidebar, "Audit Logs", "AUDIT", AccessControl.VIEW_AUDIT_LOGS);
        addNavButton(sidebar, "Reports & Settings", "REPORTS", AccessControl.GENERATE_REPORTS);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setBackground(new Color(180, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            state.logAudit(currentUser.getEmail(), "Logged out", "SUCCESS");
            dispose();
            new LoginFrame(state).setVisible(true);
        });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String label, String cardName, String requiredPerm) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBackground(new Color(38, 52, 82));
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));

        btn.addActionListener(e -> {
            if (!AccessControl.hasPermission(currentUser, requiredPerm)) {
                state.logAudit(currentUser.getEmail(), "Open " + label, "DENIED");
                JOptionPane.showMessageDialog(this,
                        "Access Denied: Your role (" + currentUser.getRole() + ") lacks permission " + requiredPerm,
                        "Unauthorized", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshAllTables();
            cardLayout.show(contentPanel, cardName);
        });

        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    // ── 1. Dashboard Panel ───────────────────────────────────────────────

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        panel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("System Overview & Role Permissions");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 10, 10));
        statsGrid.setOpaque(false);
        statUsersVal = new JLabel("0", SwingConstants.CENTER);
        statCasesVal = new JLabel("0", SwingConstants.CENTER);
        statEvidenceVal = new JLabel("0", SwingConstants.CENTER);
        statCustodyVal = new JLabel("0", SwingConstants.CENTER);
        statAuditVal = new JLabel("0", SwingConstants.CENTER);

        statsGrid.add(makeStatCard("Users", statUsersVal));
        statsGrid.add(makeStatCard("Cases", statCasesVal));
        statsGrid.add(makeStatCard("Evidence", statEvidenceVal));
        statsGrid.add(makeStatCard("Custody Events", statCustodyVal));
        statsGrid.add(makeStatCard("Audit Logs", statAuditVal));

        center.add(statsGrid, BorderLayout.NORTH);

        // Permissions Box
        JTextArea permArea = new JTextArea();
        permArea.setEditable(false);
        permArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        permArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        StringBuilder sb = new StringBuilder();
        sb.append("Active Session: ").append(currentUser.getName())
          .append(" (").append(currentUser.getEmail()).append(")\n");
        sb.append("Assigned Role : ").append(currentUser.getRole()).append("\n\n");
        sb.append("Granted Permissions:\n");

        String[] allPerms = {
            AccessControl.MANAGE_USERS, AccessControl.MANAGE_SYSTEM, AccessControl.VIEW_AUDIT_LOGS,
            AccessControl.CREATE_CASE, AccessControl.VIEW_CASES, AccessControl.UPDATE_CASE, AccessControl.DELETE_CASE,
            AccessControl.ADD_EVIDENCE, AccessControl.VIEW_EVIDENCE, AccessControl.ANALYSE_EVIDENCE,
            AccessControl.MANAGE_CHAIN_CUSTODY, AccessControl.GENERATE_REPORTS, AccessControl.VIEW_DASHBOARD
        };
        int idx = 1;
        for (String p : allPerms) {
            if (AccessControl.hasPermission(currentUser, p)) {
                sb.append(String.format("  %2d. [+] %s%n", idx++, p));
            }
        }
        permArea.setText(sb.toString());

        center.add(new JScrollPane(permArea), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel makeStatCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 230)),
                new EmptyBorder(12, 10, 12, 10)));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(new Color(39, 93, 173));
        JLabel name = new JLabel(label, SwingConstants.CENTER);
        name.setFont(new Font("SansSerif", Font.PLAIN, 12));
        name.setForeground(new Color(90, 100, 115));
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(name, BorderLayout.SOUTH);
        return card;
    }

    // ── 2. Cases Panel ───────────────────────────────────────────────────

    private JPanel createCasesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Investigation Cases");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        casesModel = new DefaultTableModel(new String[]{"Case ID", "Title", "Status", "Owner"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(casesModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn = new JButton("Create Case");
        JButton updateBtn = new JButton("Update Status");
        JButton deleteBtn = new JButton("Delete Case");

        addBtn.addActionListener(e -> {
            String caseTitle = JOptionPane.showInputDialog(this, "Enter Case Title:");
            if (caseTitle == null) return;
            try {
                String id = state.createCase(currentUser, caseTitle);
                refreshAllTables();
                JOptionPane.showMessageDialog(this, "Created " + id);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a case row first.");
                return;
            }
            String caseId = (String) casesModel.getValueAt(row, 0);
            String[] statuses = {"Open", "Under Investigation", "Closed"};
            String newStatus = (String) JOptionPane.showInputDialog(this,
                    "Select new status for " + caseId + ":", "Update Status",
                    JOptionPane.PLAIN_MESSAGE, null, statuses, casesModel.getValueAt(row, 2));
            if (newStatus == null) return;
            try {
                state.updateCaseStatus(currentUser, caseId, newStatus);
                refreshAllTables();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a case row first.");
                return;
            }
            String caseId = (String) casesModel.getValueAt(row, 0);
            try {
                state.deleteCase(currentUser, caseId);
                refreshAllTables();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        actions.add(addBtn);
        actions.add(updateBtn);
        actions.add(deleteBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // ── 3. Evidence Panel (with JFileChooser + SHA-256) ──────────────────

    private JPanel createEvidencePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Digital Evidence & SHA-256 Integrity");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        evidenceModel = new DefaultTableModel(
                new String[]{"Evidence ID", "Case ID", "Description", "Stored File", "SHA-256", "Status", "Custodian"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(evidenceModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn = new JButton("Add Evidence (Select File)");
        JButton verifyBtn = new JButton("Verify SHA-256 Integrity");

        addBtn.addActionListener(e -> openAddEvidenceDialog());
        verifyBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an evidence row first.");
                return;
            }
            String evId = (String) evidenceModel.getValueAt(row, 0);
            try {
                boolean ok = state.verifyEvidenceIntegrity(currentUser, evId);
                refreshAllTables();
                JOptionPane.showMessageDialog(this,
                        ok ? "Integrity VERIFIED: SHA-256 hash matches!" : "WARNING: File hash MISMATCH (TAMPERED)!",
                        "Integrity Check", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        actions.add(addBtn);
        actions.add(verifyBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void openAddEvidenceDialog() {
        if (state.cases.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Create a case first before adding evidence.");
            return;
        }
        String[] caseIds = state.cases.stream().map(c -> c[0]).toArray(String[]::new);
        JComboBox<String> caseBox = new JComboBox<>(caseIds);
        JTextField descField = new JTextField(18);
        JTextField fileField = new JTextField(18);
        fileField.setEditable(false);
        final File[] selectedFile = {null};

        JButton browseBtn = new JButton("Choose File...");
        browseBtn.addActionListener(ev -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = chooser.getSelectedFile();
                fileField.setText(selectedFile[0].getAbsolutePath());
                if (descField.getText().trim().isEmpty()) {
                    descField.setText(selectedFile[0].getName());
                }
            }
        });

        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.add(fileField, BorderLayout.CENTER);
        fileRow.add(browseBtn, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Case ID:"));
        form.add(caseBox);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Evidence File (optional):"));
        form.add(fileRow);

        int res = JOptionPane.showConfirmDialog(this, form, "Add Digital Evidence",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String[] rec = state.addEvidence(currentUser, (String) caseBox.getSelectedItem(),
                    descField.getText(), selectedFile[0]);
            refreshAllTables();
            JOptionPane.showMessageDialog(this,
                    "Evidence Added!\nID: " + rec[0] + "\nSHA-256: " + rec[4]);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── 4. Chain of Custody Panel ────────────────────────────────────────

    private JPanel createCustodyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Chain of Custody History");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        custodyModel = new DefaultTableModel(
                new String[]{"Timestamp", "Evidence ID", "From", "To", "Reason"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(custodyModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton transferBtn = new JButton("Record Custody Transfer");
        transferBtn.addActionListener(e -> {
            if (state.evidenceList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No evidence items available.");
                return;
            }
            String[] evIds = state.evidenceList.stream().map(ev -> ev[0]).toArray(String[]::new);
            JComboBox<String> evBox = new JComboBox<>(evIds);
            JTextField toField = new JTextField(18);
            JTextField reasonField = new JTextField(18);

            JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
            form.add(new JLabel("Evidence ID:"));
            form.add(evBox);
            form.add(new JLabel("Transfer To (Email):"));
            form.add(toField);
            form.add(new JLabel("Reason:"));
            form.add(reasonField);

            int res = JOptionPane.showConfirmDialog(this, form, "Record Custody Transfer",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            try {
                state.transferCustody(currentUser, (String) evBox.getSelectedItem(),
                        toField.getText(), reasonField.getText());
                refreshAllTables();
                JOptionPane.showMessageDialog(this, "Custody transfer recorded.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(transferBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // ── 5. Users & Permissions Panel ─────────────────────────────────────

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Registered Users & Team Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        usersModel = new DefaultTableModel(new String[]{"User ID", "Name", "Email", "Role"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(usersModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addUserBtn = new JButton("Add Team Member");
        JButton removeBtn = new JButton("Remove Selected User");

        addUserBtn.addActionListener(e -> {
            if (!AccessControl.hasPermission(currentUser, AccessControl.MANAGE_USERS)) {
                JOptionPane.showMessageDialog(this, "Admin permission required.", "Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JTextField nameF = new JTextField(16);
            JTextField emailF = new JTextField(16);
            JPasswordField passF = new JPasswordField(16);
            JComboBox<String> roleBox = new JComboBox<>(new String[]{
                    User.ROLE_INVESTIGATOR, User.ROLE_FORENSIC_EXPERT, User.ROLE_ADMIN
            });
            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            form.add(new JLabel("Name:")); form.add(nameF);
            form.add(new JLabel("Email:")); form.add(emailF);
            form.add(new JLabel("Password (min 6):")); form.add(passF);
            form.add(new JLabel("Role:")); form.add(roleBox);

            if (JOptionPane.showConfirmDialog(this, form, "Create User Account",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                User created = state.register.registerUser(nameF.getText().trim(), emailF.getText().trim(),
                        new String(passF.getPassword()), (String) roleBox.getSelectedItem());
                if (created != null) {
                    state.logAudit(currentUser.getEmail(), "Created user " + created.getEmail(), "SUCCESS");
                    refreshAllTables();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid input or duplicate email.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a user row first.");
                return;
            }
            int uid = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
            if (uid == currentUser.getUserId()) {
                JOptionPane.showMessageDialog(this, "You cannot remove your own active account.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            state.userList.removeIf(u -> u.getUserId() == uid);
            state.logAudit(currentUser.getEmail(), "Removed user ID " + uid, "SUCCESS");
            refreshAllTables();
        });

        actions.add(addUserBtn);
        actions.add(removeBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // ── 6. Audit Logs Panel ──────────────────────────────────────────────

    private JPanel createAuditPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("System Audit Logs");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        auditModel = new DefaultTableModel(new String[]{"Timestamp", "Actor", "Action", "Outcome"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(auditModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Logs");
        refreshBtn.addActionListener(e -> refreshAllTables());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshBtn);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    // ── 7. Reports & Settings Panel ──────────────────────────────────────

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Reports & Storage Settings");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(title, BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton genBtn = new JButton("Generate Report");
        JButton exportBtn = new JButton("Save Report to generated_reports/");
        JButton storageBtn = new JButton("Change Evidence Storage Path");

        genBtn.addActionListener(e -> buildReportText());
        exportBtn.addActionListener(e -> {
            buildReportText();
            try {
                File dir = new File("generated_reports");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "system_report_" + System.currentTimeMillis() + ".txt");
                try (FileWriter fw = new FileWriter(out)) {
                    fw.write(reportArea.getText());
                }
                state.logAudit(currentUser.getEmail(), "Exported report: " + out.getName(), "SUCCESS");
                JOptionPane.showMessageDialog(this, "Saved to " + out.getPath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        storageBtn.addActionListener(e -> {
            if (!AccessControl.hasPermission(currentUser, AccessControl.MANAGE_SYSTEM)) {
                JOptionPane.showMessageDialog(this, "Admin permission required.", "Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String path = JOptionPane.showInputDialog(this, "Evidence storage folder:", state.evidenceStoragePath);
            if (path != null && !path.trim().isEmpty()) {
                state.evidenceStoragePath = path.trim();
                state.logAudit(currentUser.getEmail(), "Updated storage path to " + state.evidenceStoragePath, "SUCCESS");
                buildReportText();
            }
        });

        actions.add(genBtn);
        actions.add(exportBtn);
        actions.add(storageBtn);
        panel.add(actions, BorderLayout.SOUTH);
        buildReportText();
        return panel;
    }

    private void buildReportText() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("     SECURE DIGITAL EVIDENCE - SYSTEM REPORT\n");
        sb.append("====================================================\n");
        sb.append("Generated By : ").append(currentUser.getName()).append(" (").append(currentUser.getRole()).append(")\n");
        sb.append("Timestamp    : ").append(state.now()).append("\n");
        sb.append("Storage Path : ").append(state.evidenceStoragePath).append("\n\n");
        sb.append("Summary Counts:\n");
        sb.append("  - Registered Users : ").append(state.userList.size()).append("\n");
        sb.append("  - Cases            : ").append(state.cases.size()).append("\n");
        sb.append("  - Evidence Items   : ").append(state.evidenceList.size()).append("\n");
        sb.append("  - Custody Events   : ").append(state.custodyLogs.size()).append("\n");
        sb.append("  - Audit Logs       : ").append(state.auditLogs.size()).append("\n\n");
        sb.append("Cases:\n");
        for (String[] c : state.cases) {
            sb.append(String.format("  * %s | %s | %s | Owner: %s%n", c[0], c[1], c[2], c[3]));
        }
        sb.append("\nEvidence:\n");
        for (String[] ev : state.evidenceList) {
            sb.append(String.format("  * %s (%s) | %s | Status: %s | SHA-256: %s%n",
                    ev[0], ev[1], ev[2], ev[5], ev[4]));
        }
        reportArea.setText(sb.toString());
    }

    // ── Table Refresh ────────────────────────────────────────────────────

    private void refreshAllTables() {
        statUsersVal.setText(String.valueOf(state.userList.size()));
        statCasesVal.setText(String.valueOf(state.cases.size()));
        statEvidenceVal.setText(String.valueOf(state.evidenceList.size()));
        statCustodyVal.setText(String.valueOf(state.custodyLogs.size()));
        statAuditVal.setText(String.valueOf(state.auditLogs.size()));

        casesModel.setRowCount(0);
        for (String[] c : state.cases) casesModel.addRow(c);

        evidenceModel.setRowCount(0);
        for (String[] ev : state.evidenceList) evidenceModel.addRow(ev);

        custodyModel.setRowCount(0);
        for (String[] cl : state.custodyLogs) custodyModel.addRow(cl);

        usersModel.setRowCount(0);
        for (User u : state.userList) {
            usersModel.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getRole()});
        }

        auditModel.setRowCount(0);
        for (String[] al : state.auditLogs) auditModel.addRow(al);
    }
}
