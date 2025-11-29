package Pro.WannaWork;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class WannaWorkUI {

    private User loggedInUser;
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // UI Components
    private DefaultTableModel jobsTableModel;
    private JTable jobsTable;
    private DefaultListModel<String> chatListModel;
    private DefaultListModel<String> supportListModel;
    private JList<String> chatList;
    private JList<String> supportList;
    private JTextArea chatArea;
    private JTextArea supportArea;
    private Map<String, String> currentChatPartners = new HashMap<>();
    private Map<String, String> currentSupportPartners = new HashMap<>();

    // Reference to profile text area for direct updates
    private JTextArea profileTextArea;
    // refresh instance variables 
    private DefaultTableModel postedJobsTableModel;
    private DefaultTableModel appliedJobsTableModel;
    private JTable postedJobsTable;
    private JTable appliedJobsTable;

    // Track if panels need refresh
    private boolean needsJobPanelsRefresh = false;

    public void launch() {
        frame = new JFrame("WannaWork - Find Local Work");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null);

        // Initialize core
        WannaWorkCore.initialize();

        // Set up card layout for navigation
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create initial panels
        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createRegisterPanel(), "REGISTER");

        // Create placeholder panels for others
        mainPanel.add(createPlaceholderPanel("Please log in first"), "JOBS");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "POST_JOB");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "PROFILE");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "ADMIN");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "MY_JOBS");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "CHAT");
        mainPanel.add(createPlaceholderPanel("Please log in first"), "SUPPORT");

        frame.add(mainPanel);
        showLoginScreen();
        frame.setVisible(true);
    }

    private JPanel createPlaceholderPanel(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(message, JLabel.CENTER), BorderLayout.CENTER);
        JButton backButton = new JButton("Back to Login");
        backButton.addActionListener(e -> showLoginScreen());
        panel.add(backButton, BorderLayout.SOUTH);
        return panel;
    }

    private void initializeUserPanels() {
        if (loggedInUser == null) {
            System.err.println("Cannot initialize panels: No user logged in");
            return;
        }

        try {
            System.out.println("Initializing panels for user: " + loggedInUser.name
                    + " (Admin: " + loggedInUser.isAdmin() + ")");

            // Clear main panel and recreate all panels
            mainPanel.removeAll();

            // Readd all panels
            mainPanel.add(createLoginPanel(), "LOGIN");
            mainPanel.add(createRegisterPanel(), "REGISTER");
            mainPanel.add(createJobListPanel(), "JOBS");
            mainPanel.add(createPostJobPanel(), "POST_JOB");
            mainPanel.add(createProfilePanel(), "PROFILE");

            // Admin panel - only create if user is admin
            if (loggedInUser.isAdmin()) {
                mainPanel.add(createAdminPanel(), "ADMIN");
            } else {
                mainPanel.add(createPlaceholderPanel("Admin access required"), "ADMIN");
            }

            mainPanel.add(createMyJobsPanel(), "MY_JOBS");
            mainPanel.add(createChatPanel(), "CHAT");
            mainPanel.add(createSupportPanel(), "SUPPORT");

            mainPanel.revalidate();
            mainPanel.repaint();

            System.out.println("Panels initialized successfully.");

        } catch (Exception e) {
            System.err.println("Error initializing user panels: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to initialize interface: " + e.getMessage());
        }
    }

    // Navigation methods
    private void showLoginScreen() {
        cardLayout.show(mainPanel, "LOGIN");
    }

    private void showRegisterScreen() {
        cardLayout.show(mainPanel, "REGISTER");
    }

    private void showJobList() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        refreshAllPanels();
        cardLayout.show(mainPanel, "JOBS");
    }

    private void showPostJobScreen() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        cardLayout.show(mainPanel, "POST_JOB");
    }

    private void showProfileScreen() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        refreshAllPanels();
        cardLayout.show(mainPanel, "PROFILE");
    }

    private void showAdminDashboard() {
        if (loggedInUser == null || !loggedInUser.isAdmin()) {
            showError("Admin access required.");
            showJobList();
            return;
        }
        cardLayout.show(mainPanel, "ADMIN");
    }

    private void showMyJobsScreen() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        refreshAllPanels();
        cardLayout.show(mainPanel, "MY_JOBS");
    }

    private void showChatScreen() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        refreshAllPanels();
        cardLayout.show(mainPanel, "CHAT");
    }

    private void showSupportScreen() {
        if (loggedInUser == null) {
            showLoginScreen();
            return;
        }
        refreshAllPanels();
        cardLayout.show(mainPanel, "SUPPORT");
    }

    // LOGIN PANEL
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("WannaWork", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        JPanel passwordPanel = new JPanel(new BorderLayout());
        JPasswordField passwordField = new JPasswordField(20);

        // Create eye button with Unicode eye symbol
        JButton showPasswordButton = new JButton("🙈"); // Eye emoji
        showPasswordButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        showPasswordButton.setPreferredSize(new Dimension(40, passwordField.getPreferredSize().height));
        showPasswordButton.setMargin(new Insets(0, 0, 0, 0));

        // Add action listener to toggle password visibility
        showPasswordButton.addActionListener(e -> {
            if (passwordField.getEchoChar() == '\u2022') { // If password is hidden
                passwordField.setEchoChar((char) 0); // Show password
                showPasswordButton.setText("👀"); // Open eye
            } else {
                passwordField.setEchoChar('\u2022'); // Hide password (bullet character)
                showPasswordButton.setText("🙈"); // You can use "🙈" for closed eye if preferred
            }
        });

        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(showPasswordButton, BorderLayout.EAST);

        gbc.gridx = 1;
        panel.add(passwordPanel, gbc);
       
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        loginButton.addActionListener(e -> performLogin(emailField.getText().trim(),
                new String(passwordField.getPassword())));

        registerButton.addActionListener(e -> showRegisterScreen());

        passwordField.addActionListener(e -> performLogin(emailField.getText().trim(),
                new String(passwordField.getPassword())));

        return panel;
    }

    private void performLogin(String email, String password) {
        if (!isValidEmail(email)) {
            showError("Please enter a valid email address.");
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter your password.");
            return;
        }

        try {
            loggedInUser = WannaWorkCore.loginUser(email, password);
            if (loggedInUser != null) {
                System.out.println("Login successful for: " + loggedInUser.email);

                initializeUserPanels();

                if (loggedInUser.isAdmin()) {
                    showInfo("Admin login successful!");
                    showAdminDashboard();
                } else {
                    showInfo("Login successful!");
                    showJobList();
                }
            } else {
                showError("Invalid email or password.");
            }
        } catch (Exception ex) {
            System.err.println("Login error: " + ex.getMessage());
            showError("Login failed: " + ex.getMessage());
        }
    }

    // REGISTER PANEL
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Create New Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        String[] labels = {"Name:", "Email:", "Phone:", "Password:", "Confirm Password:"};

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);

        // Phone field with digit-only validation
        JTextField phoneField = new JTextField(20);
        ((AbstractDocument) phoneField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

                if (newText.matches("\\d{0,10}")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

                if (newText.matches("\\d{0,10}")) {
                    super.insertString(fb, offset, string, attr);
                }
            }
        });

        // Password fields with view buttons
        JPanel passwordPanel = new JPanel(new BorderLayout());
        JPasswordField passwordField = new JPasswordField(20);
        JButton showPasswordButton1 = new JButton("🙈");
        showPasswordButton1.setPreferredSize(new Dimension(30, passwordField.getPreferredSize().height));
        showPasswordButton1.setMargin(new Insets(0, 0, 0, 0));
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(showPasswordButton1, BorderLayout.EAST);

        JPanel confirmPasswordPanel = new JPanel(new BorderLayout());
        JPasswordField confirmPasswordField = new JPasswordField(20);
        JButton showPasswordButton2 = new JButton("🙈");
        showPasswordButton2.setPreferredSize(new Dimension(30, confirmPasswordField.getPreferredSize().height));
        showPasswordButton2.setMargin(new Insets(0, 0, 0, 0));
        confirmPasswordPanel.add(confirmPasswordField, BorderLayout.CENTER);
        confirmPasswordPanel.add(showPasswordButton2, BorderLayout.EAST);

        JComponent[] fields = {nameField, emailField, phoneField, passwordPanel, confirmPasswordPanel};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            panel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        // Password visibility toggles
        showPasswordButton1.addActionListener(e -> {
            if (passwordField.getEchoChar() == '\u2022') {
                passwordField.setEchoChar((char) 0);
                showPasswordButton1.setText("👀");
            } else {
                passwordField.setEchoChar('\u2022');
                showPasswordButton1.setText("🙈");
            }
        });

        showPasswordButton2.addActionListener(e -> {
            if (confirmPasswordField.getEchoChar() == '\u2022') {
                confirmPasswordField.setEchoChar((char) 0);
                showPasswordButton2.setText("👀");
            } else {
                confirmPasswordField.setEchoChar('\u2022');
                showPasswordButton2.setText("🙈");
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back to Login");
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = labels.length + 1;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                showError("Please fill in all fields.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showError("Passwords do not match.");
                return;
            }

            if (!isValidEmail(email)) {
                showError("Please enter a valid email address.");
                return;
            }

            if (!isValidPhoneNumber(phone)) {
                showError("Please enter a valid phone number (numbers only, 7-10 digits).");
                return;
            }

            try {
                User newUser = WannaWorkCore.registerUser(name, email, phone, password);
                showInfo("Registration successful! Please login.");
                showLoginScreen();
            } catch (Exception ex) {
                showError("Registration failed: " + ex.getMessage());
            }
        });

        backButton.addActionListener(e -> showLoginScreen());

        return panel;
    }

    // JOB LIST PANEL
    private JPanel createJobListPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Available Jobs", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        // Navigation buttons
        JPanel navPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton postJobButton = new JButton("Post New Job");
        JButton myJobsButton = new JButton("My Jobs");
        JButton profileButton = new JButton("Profile");
        JButton chatButton = new JButton("Chat");
        JButton supportButton = new JButton("Support");

        if (loggedInUser != null && loggedInUser.isAdmin()) {
            JButton adminButton = new JButton("Admin Dashboard");
            navPanel.add(adminButton);
            adminButton.addActionListener(e -> showAdminDashboard());
        }

        navPanel.add(refreshButton);
        navPanel.add(postJobButton);
        navPanel.add(myJobsButton);
        navPanel.add(profileButton);
        navPanel.add(chatButton);
        navPanel.add(supportButton);

        JButton logoutButton = new JButton("Logout");
        navPanel.add(logoutButton);

        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Jobs table
        String[] columns = {"Title", "Description", "Location", "Payment", "Time", "Status", "Actions", "Details"};
        jobsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6 || column == 7;
            }
        };
        jobsTable = new JTable(jobsTableModel);
        JScrollPane scrollPane = new JScrollPane(jobsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button actions
        refreshButton.addActionListener(e -> refreshAllPanels());
        postJobButton.addActionListener(e -> showPostJobScreen());
        myJobsButton.addActionListener(e -> showMyJobsScreen());
        profileButton.addActionListener(e -> showProfileScreen());
        chatButton.addActionListener(e -> showChatScreen());
        supportButton.addActionListener(e -> showSupportScreen());
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        // Add action column renderer and editor
        jobsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        jobsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "action"));
        jobsTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        jobsTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox(), "details"));

        return panel;
    }

    private void refreshJobList() {
        jobsTableModel.setRowCount(0);
        List<Job> jobs = WannaWorkCore.getJobs();

        for (Job job : jobs) {
            String status = job.confirmed ? "Completed" : (job.workerId != null ? "Assigned" : "Open");

            boolean hasApplied = WannaWorkCore.hasUserAppliedToJob(loggedInUser, job);

            String actionButtonText;
            if (job.clientId.equals(loggedInUser.id)) {
                actionButtonText = "My Job";
            } else if (hasApplied) {
                actionButtonText = "Applied ✓";
            } else if (job.workerId == null) {
                actionButtonText = "Apply";
            } else {
                actionButtonText = "Full";
            }

            jobsTableModel.addRow(new Object[]{
                job.title,
                job.description.length() > 50 ? job.description.substring(0, 50) + "..." : job.description,
                job.location,
                job.expectedPayment,
                job.expectedTime,
                status,
                actionButtonText,
                "View Details"
            });
        }
    }

    // POST JOB PANEL - FIXED with automatic refresh
    private JPanel createPostJobPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Post New Job", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Job Title:", "Description:", "Location:", "Expected Payment:", "Expected Time:"};
        JTextField titleField = new JTextField(20);
        JTextArea descriptionArea = new JTextArea(4, 20);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        JTextField locationField = new JTextField(20);
        JTextField paymentField = new JTextField(20);
        JTextField timeField = new JTextField(20);

        JComponent[] fields = {titleField, descriptionScroll, locationField, paymentField, timeField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            formPanel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            formPanel.add(fields[i], gbc);
        }

        JButton submitButton = new JButton("Post Job");
        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        formPanel.add(submitButton, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        backButton.addActionListener(e -> showJobList());
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        submitButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String location = locationField.getText().trim();
            String payment = paymentField.getText().trim();
            String time = timeField.getText().trim();

            if (title.isEmpty() || description.isEmpty() || location.isEmpty() || payment.isEmpty() || time.isEmpty()) {
                showError("Please fill in all fields.");
                return;
            }

            Job newJob = new Job(title, description, location, loggedInUser.id, payment, time);
            WannaWorkCore.addJob(newJob);
            showInfo("Job posted successfully!");

            // Force refresh of My Jobs content
            refreshMyJobsContent();

            // Clear form fields
            titleField.setText("");
            descriptionArea.setText("");
            locationField.setText("");
            paymentField.setText("");
            timeField.setText("");

            showJobList();
        });

        return panel;
    }

    // PROFILE PANEL
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("My Profile", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton editButton = new JButton("Edit Profile");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(editButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        profileTextArea = new JTextArea(20, 50);
        profileTextArea.setEditable(false);
        profileTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(profileTextArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        refreshProfileContent(profileTextArea);

        backButton.addActionListener(e -> showJobList());
        editButton.addActionListener(e -> {
            showEditProfileDialog();
            refreshProfileContent(profileTextArea);
        });
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        return panel;
    }

    private void refreshProfile() {
        if (loggedInUser != null) {
            User updatedUser = WannaWorkCore.getUserById(loggedInUser.id);
            if (updatedUser != null) {
                loggedInUser.name = updatedUser.name;
                loggedInUser.email = updatedUser.email;
                loggedInUser.phoneNumber = updatedUser.phoneNumber;
                loggedInUser.setBio(updatedUser.getBio());
                loggedInUser.setSkills(updatedUser.getSkills());
            }
        }

        // Force refresh of profile content using direct reference
        if (profileTextArea != null) {
            refreshProfileContent(profileTextArea);
        }
    }

    private void refreshProfileContent(JTextArea profileArea) {
        StringBuilder sb = new StringBuilder();
        sb.append("PROFILE INFORMATION\n");
        sb.append("===================\n\n");
        sb.append("Name: ").append(loggedInUser.name).append("\n");
        sb.append("Email: ").append(loggedInUser.email).append("\n");
        sb.append("Phone: ").append(loggedInUser.phoneNumber).append("\n");
        sb.append("User Type: ").append(loggedInUser.isAdmin() ? "Administrator" : "Regular User").append("\n\n");

        // This now uses global ratings storage
        double avgRating = WannaWorkCore.getUserAverageRating(loggedInUser.id);
        sb.append("Average Rating: ").append(String.format("%.1f", avgRating)).append(" stars\n\n");

        // Display ratings and comments from other users - uses global storage
        List<Job.RatingEntry> userRatings = WannaWorkCore.getRatingsForUser(loggedInUser.id);
        if (!userRatings.isEmpty()) {
            sb.append("RECENT REVIEWS & COMMENTS\n");
            sb.append("=========================\n");

            // Show last 5 reviews to avoid cluttering
            List<Job.RatingEntry> recentRatings = userRatings.stream()
                    .sorted((r1, r2) -> Long.compare(r2.timestamp, r1.timestamp))
                    .limit(5)
                    .collect(Collectors.toList());

            for (Job.RatingEntry rating : recentRatings) {
                User rater = WannaWorkCore.getUserById(rating.fromUserId);
                String raterName = rater != null ? rater.name : "Unknown User";
                String comment = rating.comment != null && !rating.comment.trim().isEmpty()
                        ? rating.comment : "No comment provided";

                sb.append("★ ").append(rating.rating).append("/5 - ").append(raterName)
                        .append("\n   \"").append(comment).append("\"\n\n");
            }

            if (userRatings.size() > 5) {
                sb.append("... and ").append(userRatings.size() - 5).append(" more reviews\n\n");
            }
        }

        sb.append("Bio:\n").append(loggedInUser.getBio().isEmpty() ? "Not provided" : loggedInUser.getBio()).append("\n\n");
        sb.append("Skills:\n").append(loggedInUser.getSkills().isEmpty() ? "Not provided" : loggedInUser.getSkills()).append("\n\n");

        List<Job> myJobs = WannaWorkCore.getJobsByUser(loggedInUser.id);
        List<Job> myApplications = WannaWorkCore.getJobsAppliedByUser(loggedInUser);

        sb.append("JOB STATISTICS\n");
        sb.append("==============\n");
        sb.append("Jobs Posted: ").append(myJobs.size()).append("\n");
        sb.append("Jobs Applied: ").append(myApplications.size()).append("\n");

        long confirmedJobs = myApplications.stream().filter(job -> job.isApplicantConfirmed(loggedInUser.id)).count();
        long completedJobs = myApplications.stream().filter(job -> job.confirmed).count();

        profileArea.setText(sb.toString());
    }

    private void showEditProfileDialog() {
        JDialog dialog = new JDialog(frame, "Edit Profile", true);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(frame);

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField(loggedInUser.name);
        dialog.add(nameField);

        dialog.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField(loggedInUser.phoneNumber);
        dialog.add(phoneField);

        dialog.add(new JLabel("Bio:"));
        JTextArea bioArea = new JTextArea(3, 20);
        bioArea.setText(loggedInUser.getBio());
        dialog.add(new JScrollPane(bioArea));

        dialog.add(new JLabel("Skills:"));
        JTextArea skillsArea = new JTextArea(3, 20);
        skillsArea.setText(loggedInUser.getSkills());
        dialog.add(new JScrollPane(skillsArea));

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(new JLabel());
        dialog.add(buttonPanel);

        saveButton.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newPhone = phoneField.getText().trim();
            String newBio = bioArea.getText().trim();
            String newSkills = skillsArea.getText().trim();

            if (newName.isEmpty()) {
                showError("Name cannot be empty.");
                return;
            }

            if (!isValidPhoneNumber(newPhone)) {
                showError("Please enter a valid phone number (numbers only, 7-10 digits).");
                return;
            }

            loggedInUser.name = newName;
            loggedInUser.phoneNumber = newPhone;
            loggedInUser.setBio(newBio);
            loggedInUser.setSkills(newSkills);

            WannaWorkCore.updateUser(loggedInUser.id, newName, loggedInUser.email, newPhone, newBio, newSkills);

            showInfo("Profile updated successfully!");
            refreshProfile();
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // MY JOBS PANEL - FIXED with automatic refresh
    private JPanel createMyJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("My Jobs", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(refreshButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Create panels and store references to tables
        JPanel postedJobsPanel = createPostedJobsPanel();
        tabbedPane.addTab("Jobs I've Posted", postedJobsPanel);

        JPanel appliedJobsPanel = createAppliedJobsPanel();
        tabbedPane.addTab("Jobs I've Applied To", appliedJobsPanel);

        panel.add(tabbedPane, BorderLayout.CENTER);

        backButton.addActionListener(e -> showJobList());
        refreshButton.addActionListener(e -> refreshAllPanels());
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        return panel;
    }

    private JPanel createPostedJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Title", "Description", "Location", "Status", "Worker", "Completion", "Applications", "Edit"};
        postedJobsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6 || column == 7;
            }
        };
        postedJobsTable = new JTable(postedJobsTableModel);

        // Refresh the table data
        refreshPostedJobsTable(postedJobsTableModel);

        postedJobsTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        postedJobsTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "poster_completion"));

        postedJobsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        postedJobsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "posted_jobs"));

        postedJobsTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        postedJobsTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox(), "edit_job"));

        panel.add(new JScrollPane(postedJobsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAppliedJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Title", "Description", "Location", "Status", "Poster", "Completion", "Actions"};
        appliedJobsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6;
            }
        };
        appliedJobsTable = new JTable(appliedJobsTableModel);

        // Refresh the table data
        refreshAppliedJobsTable(appliedJobsTableModel);

        appliedJobsTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        appliedJobsTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "worker_completion"));

        appliedJobsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        appliedJobsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "applied_jobs"));

        panel.add(new JScrollPane(appliedJobsTable), BorderLayout.CENTER);
        return panel;
    }

    // Enhanced refresh methods for My Jobs
    private void refreshMyJobsContent() {
        // Refresh both tables directly using the stored references
        if (postedJobsTableModel != null) {
            refreshPostedJobsTable(postedJobsTableModel);
        }
        if (appliedJobsTableModel != null) {
            refreshAppliedJobsTable(appliedJobsTableModel);
        }
    }

    private void refreshPostedJobsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Job> myJobs = WannaWorkCore.getJobsByUser(loggedInUser.id);
        for (Job job : myJobs) {
            String workerName = "Not assigned";
            if (job.workerId != null) {
                User worker = WannaWorkCore.getUserById(job.workerId);
                workerName = worker != null ? worker.name : "Unknown";
            }

            String status = job.confirmed ? "Completed" : (job.workerId != null ? "Assigned" : "Open");

            String completionStatus;
            if (job.confirmed) {
                completionStatus = "Completed ✓";
            } else if (job.workerId != null) {
                completionStatus = job.completedByClient ? "Waiting Worker" : "Mark Complete";
            } else {
                completionStatus = "Not Assigned";
            }

            List<User> applicants = WannaWorkCore.getApplicantsForJob(job);
            boolean canEdit = applicants.isEmpty() && job.workerId == null;
            String editText = canEdit ? "Edit Job" : "Cannot Edit";

            String action = "View (" + applicants.size() + ")";

            model.addRow(new Object[]{
                job.title,
                job.description.length() > 30 ? job.description.substring(0, 30) + "..." : job.description,
                job.location,
                status,
                workerName,
                completionStatus,
                action,
                editText
            });
        }
    }

    private void refreshAppliedJobsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Job> myApplications = WannaWorkCore.getJobsAppliedByUser(loggedInUser);
        for (Job job : myApplications) {
            User poster = WannaWorkCore.getUserById(job.clientId);
            String posterName = poster != null ? poster.name : "Unknown";
            boolean isConfirmed = job.isApplicantConfirmed(loggedInUser.id);
            String status = isConfirmed ? "Confirmed" : "Pending";

            String completionStatus;
            if (job.confirmed) {
                completionStatus = "Completed ✓";
            } else if (isConfirmed) {
                completionStatus = job.completedByWorker ? "Waiting Poster" : "Mark Complete";
            } else {
                completionStatus = "Not Confirmed";
            }

            model.addRow(new Object[]{
                job.title,
                job.description.length() > 30 ? job.description.substring(0, 30) + "..." : job.description,
                job.location,
                status,
                posterName,
                completionStatus,
                "View Details"
            });
        }
    }

    // CHAT PANEL - FIXED to hide admin from conversations
    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Chat - Conversations with Job Partners", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(refreshButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Main chat content - Split pane for conversations list and chat area
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);

        // Left panel - Conversations list
        JPanel conversationsPanel = new JPanel(new BorderLayout());
        conversationsPanel.setBorder(BorderFactory.createTitledBorder("Job Conversations"));

        chatListModel = new DefaultListModel<>();
        chatList = new JList<>(chatListModel);
        chatList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(chatList);
        conversationsPanel.add(listScroll, BorderLayout.CENTER);

        // Right panel - Chat area
        JPanel chatAreaPanel = new JPanel(new BorderLayout());
        chatAreaPanel.setBorder(BorderFactory.createTitledBorder("Chat Messages"));

        chatArea = new JTextArea(15, 50);
        chatArea.setEditable(false);
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatAreaPanel.add(chatScroll, BorderLayout.CENTER);

        // Message input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        JTextField messageField = new JTextField();
        JButton sendButton = new JButton("Send");
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatAreaPanel.add(inputPanel, BorderLayout.SOUTH);

        splitPane.setLeftComponent(conversationsPanel);
        splitPane.setRightComponent(chatAreaPanel);
        panel.add(splitPane, BorderLayout.CENTER);

        // Actions
        backButton.addActionListener(e -> showJobList());
        refreshButton.addActionListener(e -> refreshAllPanels());
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        // Chat list selection listener
        chatList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = chatList.getSelectedValue();
                if (selected != null) {
                    String userId = extractUserIdFromDisplay(selected);
                    currentChatPartners.put("current", userId);
                    displayConversation(userId, chatArea);
                }
            }
        });

        // Send message action
        sendButton.addActionListener(e -> {
            String message = messageField.getText().trim();
            String currentPartnerId = currentChatPartners.get("current");

            if (message.isEmpty() || currentPartnerId == null) {
                showError("Please select a conversation and enter a message.");
                return;
            }

            WannaWorkCore.sendMessage(loggedInUser.id, currentPartnerId, message);
            messageField.setText("");
            displayConversation(currentPartnerId, chatArea);
            refreshChatPanel();
        });

        // Enter key to send message
        messageField.addActionListener(e -> sendButton.doClick());

        // Refresh chat panel when shown
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshChatPanel();
            }
        });

        return panel;
    }

    private void refreshChatPanel() {
        chatListModel.clear();
        currentChatPartners.clear();

        Map<String, WannaWorkCore.ChatPartnerInfo> partners = WannaWorkCore.getChatPartnersWithInfo(loggedInUser.id);

        if (partners.isEmpty()) {
            chatArea.setText("No conversations yet.\n\nTo start chatting:\n- Apply for jobs\n- Have users apply to your jobs\n- Confirm job applications\n\nChat will be available once you have job connections.");
            return;
        }

        for (Map.Entry<String, WannaWorkCore.ChatPartnerInfo> entry : partners.entrySet()) {
            WannaWorkCore.ChatPartnerInfo info = entry.getValue();

            // FIXED: Hide admin users from regular user chat
            if (!loggedInUser.isAdmin() && info.user.isAdmin()) {
                continue; // Skip admin users for regular users
            }

            // FIXED: lastMessageTime is already LocalDateTime, use getTimeAgo directly
            String timeAgo = getTimeAgo(info.lastMessageTime);

            String displayText = String.format("%s (%s) - %s",
                    info.user.name,
                    timeAgo,
                    info.lastMessage.length() > 25 ? info.lastMessage.substring(0, 25) + "..." : info.lastMessage
            );
            chatListModel.addElement(displayText);
            currentChatPartners.put(displayText, entry.getKey());
        }

        if (chatListModel.size() > 0) {
            chatList.setSelectedIndex(0);
        } else {
            chatArea.setText("No conversations available.\n\nChat with job partners will appear here once you have confirmed job connections.");
        }
    }

    // SUPPORT PANEL - SEPARATED FROM REGULAR CHAT
    private JPanel createSupportPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        if (loggedInUser.isAdmin()) {
            JLabel titleLabel = new JLabel("Support - Customer Support Dashboard", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            headerPanel.add(titleLabel, BorderLayout.NORTH);
        } else {
            JLabel titleLabel = new JLabel("Support - Contact Customer Support", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            headerPanel.add(titleLabel, BorderLayout.NORTH);
        }

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(refreshButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel supportContentPanel = new JPanel(new BorderLayout());

        if (loggedInUser.isAdmin()) {
            // Admin support view - Show all user support conversations
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            splitPane.setDividerLocation(300);

            // Left panel - Support conversations list
            JPanel supportListPanel = new JPanel(new BorderLayout());
            supportListPanel.setBorder(BorderFactory.createTitledBorder("Support Requests"));

            supportListModel = new DefaultListModel<>();
            supportList = new JList<>(supportListModel);
            supportList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane listScroll = new JScrollPane(supportList);
            supportListPanel.add(listScroll, BorderLayout.CENTER);

            // Right panel - Support chat area
            JPanel supportChatPanel = new JPanel(new BorderLayout());
            supportChatPanel.setBorder(BorderFactory.createTitledBorder("Support Conversation"));

            supportArea = new JTextArea(15, 50);
            supportArea.setEditable(false);
            JScrollPane chatScroll = new JScrollPane(supportArea);
            supportChatPanel.add(chatScroll, BorderLayout.CENTER);

            // Response input panel
            JPanel responsePanel = new JPanel(new BorderLayout());
            JTextArea responseField = new JTextArea(3, 40);
            JButton respondButton = new JButton("Send Response");
            responsePanel.add(new JLabel("Support Response:"), BorderLayout.NORTH);
            responsePanel.add(new JScrollPane(responseField), BorderLayout.CENTER);
            responsePanel.add(respondButton, BorderLayout.SOUTH);
            supportChatPanel.add(responsePanel, BorderLayout.SOUTH);

            splitPane.setLeftComponent(supportListPanel);
            splitPane.setRightComponent(supportChatPanel);
            supportContentPanel.add(splitPane, BorderLayout.CENTER);

            // Support list selection listener
            supportList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    String selected = supportList.getSelectedValue();
                    if (selected != null) {
                        String userId = extractUserIdFromSupportDisplay(selected);
                        currentSupportPartners.put("current", userId);
                        displaySupportConversation(userId, supportArea);
                    }
                }
            });

            // Send response action
            respondButton.addActionListener(e -> {
                String response = responseField.getText().trim();
                String currentUserId = currentSupportPartners.get("current");

                if (response.isEmpty() || currentUserId == null) {
                    showError("Please select a user and enter a response.");
                    return;
                }

                WannaWorkCore.sendSupportResponse(currentUserId, response);
                responseField.setText("");
                displaySupportConversation(currentUserId, supportArea);
                refreshSupportPanel();
            });

        } else {
            // User support view - Direct chat with admin
            JLabel userLabel = new JLabel("Contact Support Team", JLabel.CENTER);
            supportContentPanel.add(userLabel, BorderLayout.NORTH);

            supportArea = new JTextArea(15, 50);
            supportArea.setEditable(false);
            JScrollPane chatScroll = new JScrollPane(supportArea);
            supportContentPanel.add(chatScroll, BorderLayout.CENTER);

            JPanel messagePanel = new JPanel(new BorderLayout());
            JTextArea messageArea = new JTextArea(3, 50);
            JButton sendButton = new JButton("Send to Support");
            messagePanel.add(new JLabel("Your message to support:"), BorderLayout.NORTH);
            messagePanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
            messagePanel.add(sendButton, BorderLayout.SOUTH);
            supportContentPanel.add(messagePanel, BorderLayout.SOUTH);

            sendButton.addActionListener(e -> {
                String message = messageArea.getText().trim();
                if (message.isEmpty()) {
                    showError("Please enter a message.");
                    return;
                }
                WannaWorkCore.sendSupportMessage(loggedInUser.id, message);
                messageArea.setText("");
                refreshSupportPanel();
            });
        }

        panel.add(supportContentPanel, BorderLayout.CENTER);

        backButton.addActionListener(e -> showJobList());
        refreshButton.addActionListener(e -> refreshAllPanels());
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        // Refresh support panel when shown
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshSupportPanel();
            }
        });

        return panel;
    }

    private void refreshSupportPanel() {
        if (loggedInUser.isAdmin()) {
            // Admin view - show all support conversations
            supportListModel.clear();
            currentSupportPartners.clear();

            Map<String, List<Message>> supportConversations = WannaWorkCore.getSupportConversations();

            if (supportConversations.isEmpty()) {
                supportArea.setText("No support requests yet.");
                return;
            }

            for (String userId : supportConversations.keySet()) {
                User user = WannaWorkCore.getUserById(userId);
                if (user != null) {
                    List<Message> messages = supportConversations.get(userId);
                    if (!messages.isEmpty()) {
                        Message lastMessage = messages.get(messages.size() - 1);

                        // FIXED: sentAt is already LocalDateTime, use getTimeAgo directly
                        String timeAgo = getTimeAgo(lastMessage.sentAt);

                        String displayText = String.format("%s (%s) - %s",
                                user.name,
                                timeAgo,
                                lastMessage.content.length() > 25 ? lastMessage.content.substring(0, 25) + "..." : lastMessage.content
                        );
                        supportListModel.addElement(displayText);
                        currentSupportPartners.put(displayText, userId);
                    }
                }
            }

            if (supportListModel.size() > 0) {
                supportList.setSelectedIndex(0);
            }
        } else {
            // User view - show conversation with admin
            User admin = WannaWorkCore.getAdminUser();
            if (admin != null) {
                List<Message> messages = WannaWorkCore.getMessagesBetweenUsers(loggedInUser.id, admin.id);
                StringBuilder conversation = new StringBuilder();
                conversation.append("Support Conversation with WannaWork Support\n");
                conversation.append("===========================================\n\n");

                for (Message msg : messages) {
                    String sender = msg.fromUserId.equals(loggedInUser.id) ? "You" : "Support Team";
                    conversation.append("[").append(msg.getFormattedTime()).append("] ")
                            .append(sender).append(": ").append(msg.content).append("\n");
                }

                if (messages.isEmpty()) {
                    conversation.append("No messages yet. Send a message to get support.\n\n");
                    conversation.append("Our support team is here to help you with:\n");
                    conversation.append("- Account issues\n");
                    conversation.append("- Job posting questions\n");
                    conversation.append("- Payment concerns\n");
                    conversation.append("- Technical problems\n");
                    conversation.append("- General inquiries");
                }

                supportArea.setText(conversation.toString());
                supportArea.setCaretPosition(supportArea.getDocument().getLength());
            }
        }
    }

    private void displaySupportConversation(String userId, JTextArea supportArea) {
        List<Message> messages = WannaWorkCore.getMessagesBetweenUsers(userId, WannaWorkCore.getAdminUser().id);
        User user = WannaWorkCore.getUserById(userId);

        StringBuilder conversation = new StringBuilder();
        conversation.append("Support Conversation with: ").append(user != null ? user.name : "Unknown").append("\n");
        conversation.append("=====================================\n\n");

        for (Message msg : messages) {
            String sender = msg.fromUserId.equals(WannaWorkCore.getAdminUser().id) ? "You (Support)" : user.name;
            conversation.append("[").append(msg.getFormattedTime()).append("] ")
                    .append(sender).append(": ").append(msg.content).append("\n");
        }

        if (messages.isEmpty()) {
            conversation.append("No messages in this conversation yet.");
        }

        supportArea.setText(conversation.toString());
    }

    private String extractUserIdFromSupportDisplay(String display) {
        if (display != null && display.contains(" - ")) {
            for (Map.Entry<String, String> entry : currentSupportPartners.entrySet()) {
                if (entry.getKey().equals(display)) {
                    return entry.getValue();
                }
            }
        }
        return display;
    }

    // ADMIN PANEL
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Admin Dashboard - Welcome " + loggedInUser.name, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back to Jobs");
        JButton refreshButton = new JButton("Refresh Data");
        JButton logoutButton = new JButton("Logout");
        navPanel.add(backButton);
        navPanel.add(refreshButton);
        navPanel.add(logoutButton);
        headerPanel.add(navPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel adminContentPanel = createAdminContentPanel();
        panel.add(adminContentPanel, BorderLayout.CENTER);

        backButton.addActionListener(e -> showJobList());
        refreshButton.addActionListener(e -> {
            panel.remove(adminContentPanel);
            JPanel newAdminContent = createAdminContentPanel();
            panel.add(newAdminContent, BorderLayout.CENTER);
            panel.revalidate();
            panel.repaint();
            showInfo("Admin data refreshed!");
        });
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            showLoginScreen();
        });

        return panel;
    }

    private JPanel createAdminContentPanel() {
        JPanel adminContentPanel = new JPanel(new BorderLayout());

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int totalUsers = WannaWorkCore.getUsers().size();
        int totalJobs = WannaWorkCore.getJobs().size();
        int totalApplications = 0;
        for (Job job : WannaWorkCore.getJobs()) {
            totalApplications += job.getApplicantIds().size();
        }
        int completedJobs = (int) WannaWorkCore.getJobs().stream().filter(job -> job.confirmed).count();
        int openJobs = (int) WannaWorkCore.getJobs().stream().filter(job -> job.workerId == null).count();
        int assignedJobs = totalJobs - completedJobs - openJobs;

        statsPanel.add(createStatCard("Total Users", String.valueOf(totalUsers), Color.BLUE));
        statsPanel.add(createStatCard("Total Jobs", String.valueOf(totalJobs), Color.GREEN));
        statsPanel.add(createStatCard("Applications", String.valueOf(totalApplications), Color.ORANGE));
        statsPanel.add(createStatCard("Completed Jobs", String.valueOf(completedJobs), Color.RED));
        statsPanel.add(createStatCard("Open Jobs", String.valueOf(openJobs), Color.CYAN));
        statsPanel.add(createStatCard("Assigned Jobs", String.valueOf(assignedJobs), Color.MAGENTA));

        adminContentPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel actionsPanel = new JPanel(new FlowLayout());
        JButton manageUsersBtn = new JButton("Manage Users");
        JButton manageJobsBtn = new JButton("Manage Jobs");
        JButton viewApplicationsBtn = new JButton("View All Applications");
        JButton systemInfoBtn = new JButton("System Info");

        actionsPanel.add(manageUsersBtn);
        actionsPanel.add(manageJobsBtn);
        actionsPanel.add(viewApplicationsBtn);
        actionsPanel.add(systemInfoBtn);

        adminContentPanel.add(actionsPanel, BorderLayout.CENTER);

        JTextArea adminInfoArea = new JTextArea(10, 50);
        adminInfoArea.setEditable(false);
        adminInfoArea.setText(getAdminSystemInfo());
        JScrollPane scrollPane = new JScrollPane(adminInfoArea);
        adminContentPanel.add(scrollPane, BorderLayout.SOUTH);

        manageUsersBtn.addActionListener(e -> showAdminUsersManagement());
        manageJobsBtn.addActionListener(e -> showAdminJobsManagement());
        viewApplicationsBtn.addActionListener(e -> showAdminApplications());
        systemInfoBtn.addActionListener(e -> {
            adminInfoArea.setText(getAdminSystemInfo());
            adminInfoArea.setCaretPosition(0);
        });

        return adminContentPanel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(new Color(240, 240, 240));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setForeground(color);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private String getAdminSystemInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("SYSTEM INFORMATION\n");
        sb.append("==================\n\n");
        sb.append("Current User: ").append(loggedInUser.name).append(" (").append(loggedInUser.email).append(")\n");
        sb.append("Login Time: ").append(new Date()).append("\n\n");

        sb.append("Data Statistics:\n");
        sb.append("- Total Users: ").append(WannaWorkCore.getUsers().size()).append("\n");
        sb.append("- Total Jobs: ").append(WannaWorkCore.getJobs().size()).append("\n");
        
        int totalApplications = 0;
        for (Job job : WannaWorkCore.getJobs()) {
            totalApplications += job.getApplicantIds().size();
        }
        sb.append("- Total Applications: ").append(totalApplications).append("\n");
        sb.append("- Support Messages: ").append(DataStore.messages.size()).append("\n");
        sb.append("- Ratings: ").append(DataStore.ratings.size()).append("\n\n");

        List<User> users = WannaWorkCore.getUsers();
        long regularUsers = users.stream().filter(user -> !user.isAdmin()).count();
        long adminUsers = users.stream().filter(User::isAdmin).count();

        sb.append("User Statistics:\n");
        sb.append("- Regular Users: ").append(regularUsers).append("\n");
        sb.append("- Admin Users: ").append(adminUsers).append("\n\n");

        sb.append("Recent Job Activity:\n");
        List<Job> recentJobs = WannaWorkCore.getJobs().stream()
                .sorted((j1, j2) -> j2.createdAt.compareTo(j1.createdAt))
                .limit(5)
                .collect(Collectors.toList());

        if (recentJobs.isEmpty()) {
            sb.append("- No jobs found\n");
        } else {
            for (Job job : recentJobs) {
                String status = job.confirmed ? "Completed" : (job.workerId != null ? "Assigned" : "Open");
                sb.append("- ").append(job.title).append(" (").append(status).append(") - ").append(job.createdAt.toString().substring(0, 10)).append("\n");
            }
        }

        return sb.toString();
    }

    private void showAdminUsersManagement() {
        JDialog dialog = new JDialog(frame, "Users Management", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(frame);

        String[] columns = {"Name", "Email", "Phone", "Type", "Jobs Posted", "Edit", "Delete"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6;
            }
        };
        JTable usersTable = new JTable(model);

        List<User> users = WannaWorkCore.getUsers();
        for (User user : users) {
            List<Job> userJobs = WannaWorkCore.getJobsByUser(user.id);
            String deleteText = user.isAdmin() ? "Admin" : "Delete";

            model.addRow(new Object[]{
                user.name,
                user.email,
                user.phoneNumber,
                user.isAdmin() ? "Administrator" : "Regular User",
                userJobs.size(),
                "Edit User",
                deleteText
            });
        }

        usersTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        usersTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "admin_edit_user"));
        usersTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        usersTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "admin_delete_user"));

        JButton closeButton = new JButton("Close");
        dialog.add(new JScrollPane(usersTable), BorderLayout.CENTER);
        dialog.add(closeButton, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showAdminJobsManagement() {
        JDialog dialog = new JDialog(frame, "Jobs Management", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(700, 400);
        dialog.setLocationRelativeTo(frame);

        String[] columns = {"Title", "Client", "Worker", "Status", "Payment", "Time", "Actions"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        JTable jobsTable = new JTable(model);

        List<Job> jobs = WannaWorkCore.getJobs();
        for (Job job : jobs) {
            User client = WannaWorkCore.getUserById(job.clientId);
            User worker = job.workerId != null ? WannaWorkCore.getUserById(job.workerId) : null;
            String status = job.confirmed ? "Completed" : (job.workerId != null ? "Assigned" : "Open");

            model.addRow(new Object[]{
                job.title,
                client != null ? client.name : "Unknown",
                worker != null ? worker.name : "None",
                status,
                job.expectedPayment,
                job.expectedTime,
                "Delete"
            });
        }

        jobsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        jobsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "admin_jobs_dialog"));

        JButton closeButton = new JButton("Close");
        dialog.add(new JScrollPane(jobsTable), BorderLayout.CENTER);
        dialog.add(closeButton, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showAdminApplications() {
        JDialog dialog = new JDialog(frame, "All Applications", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(800, 400);
        dialog.setLocationRelativeTo(frame);

        String[] columns = {"Job Title", "Applicant", "Client", "Status", "Applied Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable appsTable = new JTable(model);

        for (Job job : WannaWorkCore.getJobs()) {
            List<User> applicants = WannaWorkCore.getApplicantsForJob(job);
            for (User applicant : applicants) {
                User client = WannaWorkCore.getUserById(job.clientId);
                boolean isConfirmed = job.isApplicantConfirmed(applicant.id);
                String status = isConfirmed ? "Confirmed" : "Pending";

                model.addRow(new Object[]{
                    job.title,
                    applicant.name,
                    client != null ? client.name : "Unknown",
                    status,
                    job.createdAt.toString().substring(0, 10)
                });
            }
        }

        JButton closeButton = new JButton("Close");
        dialog.add(new JScrollPane(appsTable), BorderLayout.CENTER);
        dialog.add(closeButton, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // Enhanced job applications with profile viewing
    private void showJobApplications(Job job) {
        JDialog dialog = new JDialog(frame, "Applications for: " + job.title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(frame);

        List<User> applicants = WannaWorkCore.getApplicantsForJob(job);
        String[] columns = {"Applicant", "Email", "Phone", "Status", "View Profile", "Confirm"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4 || column == 5;
            }
        };
        JTable table = new JTable(model);

        for (User applicant : applicants) {
            boolean isConfirmed = job.isApplicantConfirmed(applicant.id);
            String status = isConfirmed ? "Confirmed" : "Pending";
            String confirmText = isConfirmed ? "Confirmed" : "Confirm";

            model.addRow(new Object[]{
                applicant.name,
                applicant.email,
                applicant.phoneNumber,
                status,
                "View Profile",
                confirmText
            });
        }

        table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ApplicationButtonEditor(new JCheckBox(), job, "profile"));

        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ApplicationButtonEditor(new JCheckBox(), job, "confirm"));

        JButton closeButton = new JButton("Close");
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(closeButton, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // View applicant profile
    private void showApplicantProfile(User applicant) {
        JDialog dialog = new JDialog(frame, "Applicant Profile: " + applicant.name, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(frame);

        JTextArea profileArea = new JTextArea();
        profileArea.setEditable(false);
        profileArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder profile = new StringBuilder();
        profile.append("APPLICANT PROFILE\n");
        profile.append("=================\n\n");
        profile.append("Name: ").append(applicant.name).append("\n");
        profile.append("Email: ").append(applicant.email).append("\n");
        profile.append("Phone: ").append(applicant.phoneNumber).append("\n\n");

        double avgRating = WannaWorkCore.getUserAverageRating(applicant.id);
        profile.append("Average Rating: ").append(String.format("%.1f", avgRating)).append(" stars\n\n");

        // Display ratings and comments for the applicant
        List<Job.RatingEntry> applicantRatings = WannaWorkCore.getRatingsForUser(applicant.id);
        if (!applicantRatings.isEmpty()) {
            profile.append("RECENT REVIEWS\n");
            profile.append("==============\n");

            List<Job.RatingEntry> recentRatings = applicantRatings.stream()
                    .sorted((r1, r2) -> Long.compare(r2.timestamp, r1.timestamp))
                    .limit(3)
                    .collect(Collectors.toList());

            for (Job.RatingEntry rating : recentRatings) {
                User rater = WannaWorkCore.getUserById(rating.fromUserId);
                String raterName = rater != null ? rater.name : "Unknown User";
                String comment = rating.comment != null && !rating.comment.trim().isEmpty()
                        ? rating.comment : "No comment";

                profile.append("★ ").append(rating.rating).append("/5 - ").append(raterName)
                        .append("\n   \"").append(comment).append("\"\n\n");
            }

            if (applicantRatings.size() > 3) {
                profile.append("... and ").append(applicantRatings.size() - 3).append(" more reviews\n\n");
            }
        }

        profile.append("Bio:\n").append(applicant.getBio().isEmpty() ? "Not provided" : applicant.getBio()).append("\n\n");
        profile.append("Skills:\n").append(applicant.getSkills().isEmpty() ? "Not provided" : applicant.getSkills()).append("\n\n");

        List<Job> applicantApplications = WannaWorkCore.getJobsAppliedByUser(applicant);
        long confirmedJobs = applicantApplications.stream().filter(job -> job.isApplicantConfirmed(applicant.id)).count();

        profile.append("JOB STATISTICS\n");
        profile.append("==============\n");
        profile.append("Total Applications: ").append(applicantApplications.size()).append("\n");
        profile.append("Confirmed Jobs: ").append(confirmedJobs).append("\n");

        profileArea.setText(profile.toString());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JButton chatButton = new JButton("Start Chat");
        chatButton.addActionListener(e -> {
            currentChatPartners.put("current", applicant.id);
            showChatScreen();
            dialog.dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(chatButton);
        buttonPanel.add(closeButton);

        dialog.add(new JScrollPane(profileArea), BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // Enhanced job completion confirmation dialog
    private void showJobCompletionDialog(Job job, boolean isPoster) {
        JDialog dialog = new JDialog(frame, "Confirm Job Completion", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(frame);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String otherPartyId = job.clientId.equals(loggedInUser.id) ? job.workerId : job.clientId;
        User otherParty = WannaWorkCore.getUserById(otherPartyId);
        String otherPartyName = otherParty != null ? otherParty.name : "the other party";

        String message;
        if (isPoster) {
            message = "<html><b>Confirm Job Completion</b><br><br>"
                    + "Are you sure you want to mark this job as completed?<br><br>"
                    + "This will:<br>"
                    + "• Notify " + otherPartyName + "<br>"
                    + "• Allow both of you to rate each other<br>"
                    + "• Complete the job transaction</html>";
        } else {
            message = "<html><b>Confirm Job Completion</b><br><br>"
                    + "Are you sure you want to mark this job as completed?<br><br>"
                    + "This will:<br>"
                    + "• Notify " + otherPartyName + "<br>"
                    + "• Allow both of you to rate each other<br>"
                    + "• Complete the job transaction</html>";
        }

        JLabel messageLabel = new JLabel(message);
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton confirmButton = new JButton("Confirm Completion");
        JButton cancelButton = new JButton("Cancel");

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentPanel, BorderLayout.CENTER);

        confirmButton.addActionListener(e -> {
            boolean success;
            if (isPoster) {
                success = WannaWorkCore.markJobCompletedByClient(job);
            } else {
                success = WannaWorkCore.markJobCompletedByWorker(job);
            }

            if (success) {
                showInfo("Job completion marked successfully!");

                // Show rating dialog immediately for the current user
                showRatingDialog(job, isPoster);

                dialog.dispose();

                // Refresh all panels after completion
                refreshAllJobRelatedPanels();
            } else {
                showError("Failed to mark job completion.");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // ENHANCED Rating dialog - allow both parties to rate independently
    private void showRatingDialog(Job job, boolean isPoster) {
        JDialog dialog = new JDialog(frame, "Rate Job Experience", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(frame);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String otherPartyId = job.clientId.equals(loggedInUser.id) ? job.workerId : job.clientId;
        User otherParty = WannaWorkCore.getUserById(otherPartyId);
        String otherPartyName = otherParty != null ? otherParty.name : "the other party";
        String yourRole = isPoster ? "Job Poster" : "Worker";

        JLabel titleLabel = new JLabel("<html><center><b>Job Completion Confirmed!</b><br><br>"
                + "You were the <b>" + yourRole + "</b><br>"
                + "Please rate your experience with <b>" + otherPartyName + "</b></center></html>",
                JLabel.CENTER);
        contentPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel ratingPanel = new JPanel(new FlowLayout());
        ratingPanel.add(new JLabel("Your Rating: "));

        JComboBox<String> ratingCombo = new JComboBox<>(new String[]{"1 - Poor", "2 - Fair", "3 - Good", "4 - Very Good", "5 - Excellent"});
        ratingCombo.setSelectedIndex(4);
        ratingPanel.add(ratingCombo);

        contentPanel.add(ratingPanel, BorderLayout.CENTER);

        JPanel commentPanel = new JPanel(new BorderLayout());
        commentPanel.add(new JLabel("Your Comments (optional):"), BorderLayout.NORTH);
        JTextArea commentArea = new JTextArea(4, 35);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        contentPanel.add(commentPanel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton submitButton = new JButton("Submit Rating");
        JButton skipButton = new JButton("Skip Rating");

        buttonPanel.add(submitButton);
        buttonPanel.add(skipButton);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            int rating = ratingCombo.getSelectedIndex() + 1;
            String comment = commentArea.getText().trim();

            // Create rating for the other party - this now uses global storage
            WannaWorkCore.addRating(job.id, loggedInUser.id, otherPartyId, rating, comment);

            showInfo("Thank you for your rating! Your feedback helps build trust in the community.");
            dialog.dispose();

            // Check if job should be fully completed (both parties have completed their part)
            checkAndCompleteJob(job);
        });

        skipButton.addActionListener(e -> {
            showInfo("Job completion recorded. You can still provide feedback later from your profile.");
            dialog.dispose();

            // Check if job should be fully completed
            checkAndCompleteJob(job);
        });

        dialog.setVisible(true);
    }

    // NEW: Check if job should be marked as fully completed
    private void checkAndCompleteJob(Job job) {
        Job updatedJob = WannaWorkCore.getJobById(job.id);

        // If both parties have marked completion, remove the job from active listings
        if (updatedJob.completedByClient && updatedJob.completedByWorker) {
            WannaWorkCore.deleteCompletedJob(job.id);
            showInfo("Job fully completed! Thank you for using WannaWork.");
        } else {
            showInfo("Completion recorded. Waiting for the other party to confirm.");
        }

        refreshAllJobRelatedPanels();
    }

    // ENHANCED: Job management dialog with proper delete functionality
    private void showJobManagementDialog(Job job, List<User> applicants) {
        JDialog dialog = new JDialog(frame, "Manage Job: " + job.title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(frame);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String message;
        boolean canDelete = applicants.isEmpty() && job.workerId == null;
        boolean canEdit = applicants.isEmpty() && job.workerId == null;

        if (job.workerId != null) {
            User worker = WannaWorkCore.getUserById(job.workerId);
            String workerName = worker != null ? worker.name : "Unknown";
            message = "<html>This job is currently <b>assigned</b> to <b>" + workerName + "</b>.<br><br>"
                    + "You cannot edit or delete assigned jobs.</html>";
        } else if (!applicants.isEmpty()) {
            message = "<html>This job has <b>" + applicants.size() + " application(s)</b>.<br><br>"
                    + "You cannot edit or delete jobs with pending applications.</html>";
        } else {
            message = "<html>You can <b>edit</b> or <b>delete</b> this job.<br><br>"
                    + "Once applications are received or the job is assigned,<br>"
                    + "you will no longer be able to modify or remove it.</html>";
        }

        JLabel messageLabel = new JLabel(message);
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        if (canEdit) {
            JButton editButton = new JButton("Edit Job");
            editButton.addActionListener(e -> {
                dialog.dispose();
                showEditJobDialog(job);
            });
            buttonPanel.add(editButton);
        }

        if (canDelete) {
            JButton deleteButton = new JButton("Delete Job");
            deleteButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(dialog,
                        "Are you sure you want to delete this job?\n\"" + job.title + "\"\n\nThis action cannot be undone.",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = WannaWorkCore.deleteJob(job.id);
                    if (success) {
                        showInfo("Job deleted successfully!");
                        dialog.dispose();
                        refreshAllJobRelatedPanels();
                        showMyJobsScreen();
                    } else {
                        showError("Failed to delete job. It may have applications or be assigned.");
                    }
                }
            });
            buttonPanel.add(deleteButton);
        }

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);

        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(contentPanel, BorderLayout.CENTER);

        dialog.setVisible(true);
    }

    // Admin user editing dialog
    private void showEditUserDialog(User user) {
        JDialog dialog = new JDialog(frame, "Edit User: " + user.name, true);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(frame);

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField(user.name);
        dialog.add(nameField);

        dialog.add(new JLabel("Email:"));
        JTextField emailField = new JTextField(user.email);
        dialog.add(emailField);

        dialog.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField(user.phoneNumber);
        dialog.add(phoneField);

        dialog.add(new JLabel("Bio:"));
        JTextArea bioArea = new JTextArea(3, 20);
        bioArea.setText(user.getBio());
        dialog.add(new JScrollPane(bioArea));

        dialog.add(new JLabel("Skills:"));
        JTextArea skillsArea = new JTextArea(3, 20);
        skillsArea.setText(user.getSkills());
        dialog.add(new JScrollPane(skillsArea));

        dialog.add(new JLabel("New Password (optional):"));
        JPasswordField passwordField = new JPasswordField();
        dialog.add(passwordField);

        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(new JLabel());
        dialog.add(buttonPanel);

        saveButton.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();
            String newBio = bioArea.getText().trim();
            String newSkills = skillsArea.getText().trim();
            String newPassword = new String(passwordField.getPassword());

            if (newName.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
                showError("Name, email, and phone cannot be empty.");
                return;
            }

            if (!isValidEmail(newEmail)) {
                showError("Please enter a valid email address.");
                return;
            }

            if (!isValidPhoneNumber(newPhone)) {
                showError("Please enter a valid phone number.");
                return;
            }

            boolean success = WannaWorkCore.updateUser(user.id, newName, newEmail, newPhone, newBio, newSkills);

            if (!newPassword.isEmpty()) {
                if (newPassword.length() < 6) {
                    showError("Password must be at least 6 characters long.");
                    return;
                }
                WannaWorkCore.updateUserPassword(user.id, newPassword);
            }

            if (success) {
                showInfo("User updated successfully!");
                dialog.dispose();
                Window parent = SwingUtilities.windowForComponent(dialog);
                if (parent instanceof JDialog) {
                    parent.dispose();
                    showAdminUsersManagement();
                }
            } else {
                showError("Failed to update user.");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showEditJobDialog(Job job) {
        JDialog dialog = new JDialog(frame, "Edit Job: " + job.title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(frame);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Job Title:", "Description:", "Location:", "Expected Payment:", "Expected Time:"};
        JTextField titleField = new JTextField(job.title, 20);
        JTextArea descriptionArea = new JTextArea(job.description, 4, 20);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        JTextField locationField = new JTextField(job.location, 20);
        JTextField paymentField = new JTextField(job.expectedPayment, 20);
        JTextField timeField = new JTextField(job.expectedTime, 20);

        JComponent[] fields = {titleField, descriptionScroll, locationField, paymentField, timeField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            formPanel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            formPanel.add(fields[i], gbc);
        }

        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        saveButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String location = locationField.getText().trim();
            String payment = paymentField.getText().trim();
            String time = timeField.getText().trim();

            if (title.isEmpty() || description.isEmpty() || location.isEmpty() || payment.isEmpty() || time.isEmpty()) {
                showError("Please fill in all fields.");
                return;
            }

            job.title = title;
            job.description = description;
            job.location = location;
            job.expectedPayment = payment;
            job.expectedTime = time;

            WannaWorkCore.updateJob(job);

            showInfo("Job updated successfully!");
            dialog.dispose();
            refreshAllJobRelatedPanels();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showJobDetails(Job job) {
        JDialog dialog = new JDialog(frame, "Job Details: " + job.title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(frame);

        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder details = new StringBuilder();
        details.append("JOB DETAILS\n");
        details.append("===========\n\n");
        details.append("Title: ").append(job.title).append("\n");
        details.append("Description: ").append(job.description).append("\n");
        details.append("Location: ").append(job.location).append("\n");
        details.append("Expected Payment: ").append(job.expectedPayment).append("\n");
        details.append("Expected Time: ").append(job.expectedTime).append("\n");
        details.append("Posted: ").append(job.createdAt.toString().substring(0, 10)).append("\n");

        User client = WannaWorkCore.getUserById(job.clientId);
        details.append("Posted By: ").append(client != null ? client.name : "Unknown").append("\n");

        if (job.workerId != null) {
            User worker = WannaWorkCore.getUserById(job.workerId);
            details.append("Assigned To: ").append(worker != null ? worker.name : "Unknown").append("\n");
        }

        details.append("Completion Status:\n");
        details.append("- Poster Confirmed: ").append(job.completedByClient ? "Yes" : "No").append("\n");
        details.append("- Worker Confirmed: ").append(job.completedByWorker ? "Yes" : "No").append("\n");
        details.append("- Fully Completed: ").append(job.confirmed ? "Yes" : "No").append("\n");

        details.append("Status: ").append(job.confirmed ? "Completed" : (job.workerId != null ? "Assigned" : "Open")).append("\n");

        detailsArea.setText(details.toString());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        dialog.add(closeButton, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // NEW: Enhanced refresh method for all job-related panels
    private void refreshAllJobRelatedPanels() {
        refreshJobList();
        refreshMyJobsContent();
        refreshProfile();

        // Force UI update
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // Global refresh method - SIMPLIFIED
    private void refreshAllPanels() {
        if (loggedInUser == null) {
            return;
        }

        // Refresh all panels directly
        refreshJobList();
        refreshMyJobsContent(); // This will now work properly
        refreshProfile();
        refreshChatPanel();
        refreshSupportPanel();
    }

    // Helper methods
    private String getTimeAgo(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "Just now";
        }

        try {
            LocalDateTime now = LocalDateTime.now();
            Duration duration = Duration.between(dateTime, now);

            long minutes = duration.toMinutes();
            long hours = duration.toHours();
            long days = duration.toDays();

            if (minutes < 1) {
                return "Just now";
            }
            if (minutes < 60) {
                return minutes + "m ago";
            }
            if (hours < 24) {
                return hours + "h ago";
            }
            if (days < 7) {
                return days + "d ago";
            }

            return dateTime.format(DateTimeFormatter.ofPattern("MMM dd"));
        } catch (Exception e) {
            return "Just now";
        }
    }

    private void displayConversation(String partnerId, JTextArea chatArea) {
        List<Message> messages = WannaWorkCore.getMessagesBetweenUsers(loggedInUser.id, partnerId);
        User partner = WannaWorkCore.getUserById(partnerId);

        StringBuilder chatHistory = new StringBuilder();
        chatHistory.append("Conversation with: ").append(partner != null ? partner.name : "Unknown").append("\n");
        chatHistory.append("=====================================\n\n");

        for (Message msg : messages) {
            String senderName = msg.fromUserId.equals(loggedInUser.id) ? "You"
                    : (partner != null ? partner.name : "Unknown");
            chatHistory.append("[").append(msg.getFormattedTime()).append("] ")
                    .append(senderName).append(": ").append(msg.content).append("\n");
        }

        chatArea.setText(chatHistory.toString());
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private String extractUserIdFromDisplay(String display) {
        if (display != null && display.contains(" - ")) {
            for (Map.Entry<String, String> entry : currentChatPartners.entrySet()) {
                if (entry.getKey().equals(display)) {
                    return entry.getValue();
                }
            }
        }
        return display;
    }

    private boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }

    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }

        String cleanPhone = phone.replaceAll("[\\s\\-\\(\\)]", "");

        if (!cleanPhone.matches("\\d+")) {
            return false;
        }

        if (cleanPhone.length() > 10) {
            return false;
        }

        if (cleanPhone.length() < 7) {
            return false;
        }

        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // ButtonRenderer class
    class ButtonRenderer extends JButton implements TableCellRenderer {

        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());

            if (value != null) {
                String text = value.toString();
                if (text.equals("Applied ✓") || text.equals("Full") || text.equals("My Job")
                        || text.equals("Admin") || text.equals("Completed ✓") || text.equals("Not Assigned")
                        || text.equals("Not Confirmed") || text.equals("Confirmed") || text.equals("Cannot Edit")
                        || text.equals("Waiting Worker") || text.equals("Waiting Poster")) {
                    setEnabled(false);
                } else {
                    setEnabled(true);
                }
            }
            return this;
        }
    }

    // ButtonEditor class with FIXED refresh functionality
    class ButtonEditor extends DefaultCellEditor {

        private JButton button;
        private String label;
        private boolean isPushed;
        private String buttonType;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox, String buttonType) {
            super(checkBox);
            this.buttonType = buttonType;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                switch (buttonType) {
                    case "action":
                        handleJobAction(currentRow);
                        break;
                    case "details":
                        handleJobDetails(currentRow);
                        break;
                    case "admin_edit_user":
                        handleAdminUserEdit(currentRow);
                        break;
                    case "admin_delete_user":
                        handleAdminUserDialogAction(currentRow);
                        break;
                    case "admin_jobs_dialog":
                        handleAdminJobDialogAction(currentRow);
                        break;
                    case "posted_jobs":
                        handlePostedJobAction(currentRow);
                        break;
                    case "applied_jobs":
                        handleAppliedJobAction(currentRow);
                        break;
                    case "poster_completion":
                        handlePosterCompletion(currentRow);
                        break;
                    case "worker_completion":
                        handleWorkerCompletion(currentRow);
                        break;
                    case "edit_job":
                        handleEditJob(currentRow);
                        break;
                }
            }
            isPushed = false;
            return label;
        }

        private void handleJobAction(int row) {
            List<Job> jobs = WannaWorkCore.getJobs();
            if (row < jobs.size()) {
                Job job = jobs.get(row);

                if (label.equals("Apply")) {
                    if (job.clientId.equals(loggedInUser.id)) {
                        showError("You cannot apply to your own job.");
                        return;
                    }

                    WannaWorkCore.applyForJob(loggedInUser, job);

                    // Refresh My Jobs content to show the new application
                    refreshMyJobsContent();

                    showInfo("Application submitted successfully!");
                    refreshJobList(); // Immediate refresh
                } else if (label.equals("View Applications")) {
                    showJobApplications(job);
                }
            }
        }

        private void handleJobDetails(int row) {
            List<Job> jobs = WannaWorkCore.getJobs();
            if (row < jobs.size()) {
                Job job = jobs.get(row);
                showJobDetails(job);
            }
        }

        private void handleAppliedJobAction(int row) {
            List<Job> myApplications = WannaWorkCore.getJobsAppliedByUser(loggedInUser);
            if (row < myApplications.size()) {
                Job job = myApplications.get(row);
                showJobDetails(job);
            }
        }

        private void handleAdminUserDialogAction(int row) {
            List<User> users = WannaWorkCore.getUsers();
            if (row < users.size()) {
                User userToDelete = users.get(row);

                if (userToDelete.isAdmin()) {
                    showError("Cannot delete admin users.");
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to delete user: " + userToDelete.name + "?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = WannaWorkCore.deleteUser(userToDelete.id);
                    if (success) {
                        showInfo("User deleted successfully.");
                        Window parent = SwingUtilities.windowForComponent(button);
                        if (parent instanceof JDialog) {
                            parent.dispose();
                            showAdminUsersManagement();
                        }
                    } else {
                        showError("Failed to delete user.");
                    }
                }
            }
        }

        private void handleAdminUserEdit(int row) {
            List<User> users = WannaWorkCore.getUsers();
            if (row < users.size()) {
                User userToEdit = users.get(row);
                showEditUserDialog(userToEdit);
            }
        }

        private void handleAdminJobDialogAction(int row) {
            List<Job> jobs = WannaWorkCore.getJobs();
            if (row < jobs.size()) {
                Job jobToDelete = jobs.get(row);

                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to delete job: " + jobToDelete.title + "?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = WannaWorkCore.deleteJob(jobToDelete.id);
                    if (success) {
                        showInfo("Job deleted successfully.");
                        Window parent = SwingUtilities.windowForComponent(button);
                        if (parent instanceof JDialog) {
                            parent.dispose();
                            showAdminJobsManagement();
                        }
                    } else {
                        showError("Failed to delete job.");
                    }
                }
            }
        }

        private void handlePostedJobAction(int row) {
            List<Job> myJobs = WannaWorkCore.getJobsByUser(loggedInUser.id);
            if (row < myJobs.size()) {
                Job job = myJobs.get(row);
                showJobApplications(job);
            }
        }

        private void handlePosterCompletion(int row) {
            List<Job> myJobs = WannaWorkCore.getJobsByUser(loggedInUser.id);
            if (row < myJobs.size()) {
                Job job = myJobs.get(row);
                if (job.workerId != null && !job.completedByClient) {
                    showJobCompletionDialog(job, true);
                }
            }
        }

        private void handleWorkerCompletion(int row) {
            List<Job> myApplications = WannaWorkCore.getJobsAppliedByUser(loggedInUser);
            if (row < myApplications.size()) {
                Job job = myApplications.get(row);
                if (job.isApplicantConfirmed(loggedInUser.id) && !job.completedByWorker) {
                    showJobCompletionDialog(job, false);
                }
            }
        }

        private void handleEditJob(int row) {
            List<Job> myJobs = WannaWorkCore.getJobsByUser(loggedInUser.id);
            if (row < myJobs.size()) {
                Job job = myJobs.get(row);

                List<User> applicants = WannaWorkCore.getApplicantsForJob(job);

                // Show management dialog instead of direct edit
                showJobManagementDialog(job, applicants);
            }
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    // ApplicationButtonEditor for profile viewing
    class ApplicationButtonEditor extends DefaultCellEditor {

        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        private JTable applicationsTable;
        private Job job;
        private String actionType;

        public ApplicationButtonEditor(JCheckBox checkBox, Job job, String actionType) {
            super(checkBox);
            this.job = job;
            this.actionType = actionType;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            applicationsTable = table;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                if (actionType.equals("confirm") && label.equals("Confirm")) {
                    List<User> applicants = WannaWorkCore.getApplicantsForJob(job);
                    if (currentRow < applicants.size()) {
                        User applicant = applicants.get(currentRow);
                        boolean success = WannaWorkCore.confirmApplication(job.id, applicant.id);
                        if (success) {
                            Window parent = SwingUtilities.windowForComponent(applicationsTable);
                            if (parent instanceof JDialog) {
                                ((JDialog) parent).dispose();
                                showJobApplications(job);
                            }
                            showInfo("Application confirmed! " + applicant.name + " is now assigned to the job.");

                            // Set flag to refresh job panels automatically
                            needsJobPanelsRefresh = true;
                        }
                    }
                } else if (actionType.equals("profile")) {
                    List<User> applicants = WannaWorkCore.getApplicantsForJob(job);
                    if (currentRow < applicants.size()) {
                        User applicant = applicants.get(currentRow);
                        showApplicantProfile(applicant);
                    }
                }
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}