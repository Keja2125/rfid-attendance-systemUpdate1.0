package ui;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.time.LocalDate;
import javax.swing.*;
import model.*;
import service.*;
import util.*;

/**
 * Dialog for adding new users or editing existing users.
 * Includes form validation, photo upload, and role-based fields.
 */
public class AddEditUserDialog extends JDialog {
    
    private UserService userService;
    private AdminPanel parentPanel;
    private int userId;
    private boolean isEditMode;
    
    private JTextField rfidField;
    private JTextField nameField;
    private JComboBox<String> roleComboBox;
    private JComboBox<String> statusComboBox;
    private JTextField emailField;
    private JSpinner birthdaySpinner;
    private JTextField gradeField;
    private JTextField sectionField;
    private JComboBox<String> classTypeComboBox;
    private JLabel photoLabel;
    private JButton photoButton;
    private String selectedPhotoPath = null;
    
    private JPanel studentFieldsPanel;
    
    public AddEditUserDialog(AdminPanel parent, int userId) {
        super(parent, userId == -1 ? "Add New User" : "Edit User", true);
        this.parentPanel = parent;
        this.userId = userId;
        this.isEditMode = (userId != -1);
        this.userService = new UserService();
        
        setSize(600, 700);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        setupUI();
        
        if (isEditMode) {
            loadUserData();
        }
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Constants.MAROON);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        String title = isEditMode ? "EDIT USER INFORMATION" : "ADD NEW USER";
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Constants.GOLDEN_YELLOW);
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Photo Section
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        photoPanel.setBorder(BorderFactory.createTitledBorder("Photo"));
        
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(150, 150));
        photoLabel.setBorder(BorderFactory.createLineBorder(Constants.MAROON, 2));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setText("No Photo");
        
        photoButton = new JButton("Upload Photo");
        photoButton.addActionListener(e -> selectPhoto());
        
        JPanel photoControlPanel = new JPanel();
        photoControlPanel.setLayout(new BoxLayout(photoControlPanel, BoxLayout.Y_AXIS));
        photoControlPanel.add(photoLabel);
        photoControlPanel.add(Box.createVerticalStrut(10));
        photoControlPanel.add(photoButton);
        
        photoPanel.add(photoControlPanel);
        formPanel.add(photoPanel);
        formPanel.add(Box.createVerticalStrut(15));
        
        // Basic Info
        JPanel basicPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        basicPanel.setBorder(BorderFactory.createTitledBorder("Basic Information"));
        
        basicPanel.add(new JLabel("RFID UID *:"));
        rfidField = new JTextField();
        // ✅ FIXED: RFID field is now always enabled
        // If you want a warning when editing, add it as a tooltip:
        if (isEditMode) {
            rfidField.setToolTipText("⚠ Warning: Changing RFID UID may affect attendance records");
            rfidField.setBackground(new Color(255, 255, 200)); // Light yellow background as warning
        }
        basicPanel.add(rfidField);
        
        basicPanel.add(new JLabel("Full Name *:"));
        nameField = new JTextField();
        basicPanel.add(nameField);
        
        basicPanel.add(new JLabel("Role *:"));
        String[] roles = {Constants.Role.STUDENT, Constants.Role.TEACHER, Constants.Role.ADMIN};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.addActionListener(e -> toggleStudentFields());
        basicPanel.add(roleComboBox);
        
        basicPanel.add(new JLabel("Status *:"));
        String[] statuses = {Constants.Status.ACTIVE, Constants.Status.INACTIVE};
        statusComboBox = new JComboBox<>(statuses);
        basicPanel.add(statusComboBox);
        
        basicPanel.add(new JLabel("Parent/Contact Email:"));
        emailField = new JTextField();
        basicPanel.add(emailField);
        
        basicPanel.add(new JLabel("Birthday:"));
        SpinnerDateModel dateModel = new SpinnerDateModel();
        birthdaySpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(birthdaySpinner, "yyyy-MM-dd");
        birthdaySpinner.setEditor(dateEditor);
        birthdaySpinner.setValue(java.sql.Date.valueOf(LocalDate.now().minusYears(10)));
        basicPanel.add(birthdaySpinner);
        
        formPanel.add(basicPanel);
        formPanel.add(Box.createVerticalStrut(15));
        
        // Student-specific fields
        studentFieldsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        studentFieldsPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        
        studentFieldsPanel.add(new JLabel("Grade *:"));
        gradeField = new JTextField();
        studentFieldsPanel.add(gradeField);
        
        studentFieldsPanel.add(new JLabel("Section *:"));
        sectionField = new JTextField();
        studentFieldsPanel.add(sectionField);
        
        studentFieldsPanel.add(new JLabel("Class Type *:"));
        String[] classTypes = {Constants.ClassType.MORNING, Constants.ClassType.AFTERNOON};
        classTypeComboBox = new JComboBox<>(classTypes);
        studentFieldsPanel.add(classTypeComboBox);
        
        formPanel.add(studentFieldsPanel);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton saveButton = new JButton(isEditMode ? "Update" : "Add User");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setBackground(Constants.DARK_GOLD);
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveUser());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Initialize visibility
        toggleStudentFields();
    }
    
    private void toggleStudentFields() {
        String selectedRole = (String) roleComboBox.getSelectedItem();
        boolean isStudent = Constants.Role.STUDENT.equals(selectedRole);
        studentFieldsPanel.setVisible(isStudent);
        pack();
    }
    
    private void selectPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif");
            }
            
            @Override
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedPhotoPath = selectedFile.getAbsolutePath();
            
            // Display preview
            ImageIcon icon = new ImageIcon(selectedPhotoPath);
            Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(img));
            photoLabel.setText("");
        }
    }
    
    private void loadUserData() {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "User not found!");
                dispose();
                return;
            }
            
            rfidField.setText(user.getRfidUid());
            nameField.setText(user.getFullName());
            roleComboBox.setSelectedItem(user.getRole());
            statusComboBox.setSelectedItem(user.getStatus());
            emailField.setText(user.getParentEmail() != null ? user.getParentEmail() : "");
            
            if (user.getBirthday() != null) {
                birthdaySpinner.setValue(user.getBirthday());
            }
            
            if (user.getPhotoPath() != null && new File(user.getPhotoPath()).exists()) {
                selectedPhotoPath = user.getPhotoPath();
                ImageIcon icon = new ImageIcon(selectedPhotoPath);
                Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(img));
                photoLabel.setText("");
            }
            
            // Load student info if applicable
            if (user.isStudent()) {
                Student student = userService.getStudentInfo(userId);
                if (student != null) {
                    gradeField.setText(student.getGrade());
                    sectionField.setText(student.getSection());
                    classTypeComboBox.setSelectedItem(student.getClassType());
                }
            }
            
            toggleStudentFields();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading user: " + e.getMessage());
        }
    }
    
    private void saveUser() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Create User object
            User user = new User();
            if (isEditMode) {
                user.setUserId(userId);
            }
            
            user.setRfidUid(rfidField.getText().trim());
            user.setFullName(nameField.getText().trim());
            user.setRole((String) roleComboBox.getSelectedItem());
            user.setStatus((String) statusComboBox.getSelectedItem());
            
            String email = emailField.getText().trim();
            user.setParentEmail(email.isEmpty() ? null : email);
            
            java.util.Date birthday = (java.util.Date) birthdaySpinner.getValue();
            user.setBirthday(new Date(birthday.getTime()));
            
            // Handle photo
            if (selectedPhotoPath != null) {
                String photoFileName = System.currentTimeMillis() + "_" + 
                                      user.getFullName().replace(" ", "_") + ".jpg";
                File destFile = new File(Constants.PHOTO_DIRECTORY + photoFileName);
                
                // Copy photo to photos directory
                Files.copy(new File(selectedPhotoPath).toPath(), 
                          destFile.toPath(), 
                          StandardCopyOption.REPLACE_EXISTING);
                
                user.setPhotoPath(destFile.getAbsolutePath());
            } else if (isEditMode) {
                // Keep existing photo in edit mode
                User existing = userService.getUserById(userId);
                user.setPhotoPath(existing.getPhotoPath());
            }
            
            // Create Student object if applicable
            Student student = null;
            if (Constants.Role.STUDENT.equals(user.getRole())) {
                student = new Student();
                if (isEditMode) {
                    student.setUserId(userId);
                }
                student.setGrade(gradeField.getText().trim());
                student.setSection(sectionField.getText().trim());
                student.setClassType((String) classTypeComboBox.getSelectedItem());
            }
            
            // Save to database
            if (isEditMode) {
                userService.updateUser(user, student);
                JOptionPane.showMessageDialog(this, "User updated successfully!");
            } else {
                int newUserId = userService.addUser(user, student);
                JOptionPane.showMessageDialog(this, "User added successfully! User ID: " + newUserId);
            }
            
            // Refresh parent panel and close
            parentPanel.loadUsers();
            dispose();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving user: " + e.getMessage(), 
                                         "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInputs() {
        // Required fields
        if (rfidField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "RFID UID is required!");
            rfidField.requestFocus();
            return false;
        }
        
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required!");
            nameField.requestFocus();
            return false;
        }
        
        // ✅ FIXED: Validate RFID UID format in both add and edit modes
        try {
            Long.parseLong(rfidField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "RFID UID must be numeric!");
            rfidField.requestFocus();
            return false;
        }
        
        // ✅ ADDED: Check for duplicate RFID when editing (if changed)
        if (isEditMode) {
            try {
                User currentUser = userService.getUserById(userId);
                String newRfid = rfidField.getText().trim();
                
                // If RFID changed, warn user and check for duplicates
                if (!newRfid.equals(currentUser.getRfidUid())) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "⚠ Warning: You are changing the RFID UID.\n" +
                        "This may affect attendance records.\n\n" +
                        "Are you sure you want to continue?",
                        "Confirm RFID Change",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (confirm != JOptionPane.YES_OPTION) {
                        return false;
                    }
                    
                    // Check if new RFID already exists for another user
                    User existingUser = userService.getUserByRfid(newRfid);
                    if (existingUser != null && existingUser.getUserId() != userId) {
                        JOptionPane.showMessageDialog(this,
                            "RFID UID '" + newRfid + "' is already assigned to another user!",
                            "Duplicate RFID",
                            JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // Validate email format if provided
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches(Constants.Validation.EMAIL_PATTERN)) {
            JOptionPane.showMessageDialog(this, "Invalid email format!");
            emailField.requestFocus();
            return false;
        }
        
        // Validate student fields
        if (Constants.Role.STUDENT.equals(roleComboBox.getSelectedItem())) {
            if (gradeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Grade is required for students!");
                gradeField.requestFocus();
                return false;
            }
            
            if (sectionField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Section is required for students!");
                sectionField.requestFocus();
                return false;
            }
        }
        
        return true;
    }
}