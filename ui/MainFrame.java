package ui;

import database.DatabaseManager;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.*;
import model.*;
import service.*;
import util.*;

/**
 * Main application window for RFID attendance scanning.
 * Displays real-time clock, scan status, and user profiles.
 */
public class MainFrame extends JFrame {
    
    private AttendanceService attendanceService;
    private UserService userService;
    private EmailService emailService;
    
    private JTextField hiddenRfidField;
    private JLabel statusLabel;
    private JLabel clockLabel;
    private JPanel profilePanel;
    private boolean adminScanMode = false;
    private Timer clockTimer;
    private boolean isFullScreen = false;
    
    public MainFrame() {
        // Initialize services
        attendanceService = new AttendanceService();
        userService = new UserService();
        emailService = EmailService.getInstance();
        
        // Setup window
        setTitle("");
        setSize(Constants.UIDimensions.MAIN_FRAME_WIDTH, Constants.UIDimensions.MAIN_FRAME_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create photos directory
        new File(Constants.PHOTO_DIRECTORY).mkdirs();
        
        // Setup UI
        setupUI();
        setupKeyboardShortcuts();
        startClock();
        
        setVisible(true);
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Color.WHITE);
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.MAROON);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = new JLabel(Constants.APP_TITLE, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Constants.GOLDEN_YELLOW);
        
        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        clockLabel.setForeground(Constants.GOLDEN_YELLOW);
        clockLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel titleClockPanel = new JPanel(new BorderLayout());
        titleClockPanel.setOpaque(false);
        titleClockPanel.add(titleLabel, BorderLayout.CENTER);
        titleClockPanel.add(clockLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titleClockPanel, BorderLayout.CENTER);
        
        // Hidden RFID input field
        hiddenRfidField = new JTextField();
        hiddenRfidField.setPreferredSize(new Dimension(0, 0));
        hiddenRfidField.setBorder(null);
        hiddenRfidField.setOpaque(false);
        hiddenRfidField.addActionListener(e -> processRfidScan());
        headerPanel.add(hiddenRfidField, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Center Panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Constants.MAROON, 2),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        
        statusLabel = new JLabel(Constants.Messages.SCAN_PROMPT, SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 24));
        statusLabel.setForeground(Constants.MAROON);
        statusPanel.add(statusLabel, BorderLayout.NORTH);
        
        profilePanel = new JPanel();
        profilePanel.setBackground(Color.WHITE);
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        statusPanel.add(profilePanel, BorderLayout.CENTER);
        
        centerPanel.add(statusPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Footer Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        footerPanel.setBackground(Constants.MAROON);
        
        JLabel instructionLabel = new JLabel(Constants.APP_COPYRIGHT);
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        instructionLabel.setForeground(Constants.GOLDEN_YELLOW);
        footerPanel.add(instructionLabel);
        
        add(footerPanel, BorderLayout.SOUTH);
        
        SwingUtilities.invokeLater(() -> hiddenRfidField.requestFocusInWindow());
    }
    
    private void setupKeyboardShortcuts() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();
        
        // ✅ Ctrl+F11 for full screen toggle (hard lock)
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, InputEvent.CTRL_DOWN_MASK), "toggleFullScreen");
        actionMap.put("toggleFullScreen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleFullScreen();
            }
        });
        
        // ✅ Ctrl+0 to Open Admin Panel
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, InputEvent.CTRL_DOWN_MASK), "openAdmin");
        actionMap.put("openAdmin", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAdminPanel();
            }
        });
        
        // ✅ REMOVED: ESC to exit full screen
        
        // Ctrl+Q to exit
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), "exitApp");
        actionMap.put("exitApp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // F5 to refresh
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh");
        actionMap.put("refresh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearProfile();
                statusLabel.setText(Constants.Messages.SCAN_PROMPT);
                statusLabel.setForeground(Constants.MAROON);
                hiddenRfidField.requestFocusInWindow();
            }
        });
        
        // Keep focus on RFID field
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                hiddenRfidField.requestFocusInWindow();
            }
        });
    }
    
    private void toggleFullScreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        if (!isFullScreen) {
            // Enter full screen
            dispose();
            setUndecorated(true);
            device.setFullScreenWindow(this);
            setVisible(true);
            isFullScreen = true;
            
            // ✅ UPDATED: Show notification without ESC mention
            statusLabel.setText("Full Screen Mode - Press Ctrl+F11 to exit");
            statusLabel.setForeground(Constants.DARK_GOLD);
            
            Timer timer = new Timer(2000, e -> {
                if (statusLabel.getText().contains("Full Screen")) {
                    statusLabel.setText(Constants.Messages.SCAN_PROMPT);
                    statusLabel.setForeground(Constants.MAROON);
                }
            });
            timer.setRepeats(false);
            timer.start();
            
        } else {
            // Exit full screen
            device.setFullScreenWindow(null);
            dispose();
            setUndecorated(false);
            setVisible(true);
            isFullScreen = false;
            
            // Restore original size
            setSize(Constants.UIDimensions.MAIN_FRAME_WIDTH, Constants.UIDimensions.MAIN_FRAME_HEIGHT);
            setLocationRelativeTo(null);
        }
        
        hiddenRfidField.requestFocusInWindow();
    }
    
    private void startClock() {
        clockTimer = new Timer(Constants.Timers.CLOCK_UPDATE_INTERVAL, e -> updateClock());
        clockTimer.start();
        updateClock();
    }
    
    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        clockLabel.setText(TimeFormatter.formatClock(now));
    }
    
    private void processRfidScan() {
        String rfidUid = hiddenRfidField.getText().trim();
        hiddenRfidField.setText("");
        
        if (rfidUid.isEmpty()) return;
        
        // Check if admin card
        if (rfidUid.equals(Constants.DEFAULT_ADMIN_UID)) {
            if (adminScanMode) {
                adminScanMode = false;
                statusLabel.setText("Admin mode deactivated");
                statusLabel.setForeground(Constants.MAROON);
                clearProfile();
                
                Timer timer = new Timer(2000, e -> {
                    statusLabel.setText(Constants.Messages.SCAN_PROMPT);
                    ((Timer)e.getSource()).stop();
                });
                timer.setRepeats(false);
                timer.start();
            } else {
                adminScanMode = true;
                openAdminPanel();
            }
            return;
        }
        
        // Process regular attendance
        processAttendance(rfidUid);
        
        SwingUtilities.invokeLater(() -> hiddenRfidField.requestFocusInWindow());
    }
    
    private void processAttendance(String rfidUid) {
        try {
            // Process attendance using service
            AttendanceRecord record = attendanceService.processAttendance(rfidUid);
            
            // Get user info
            User user = userService.getUserByRfid(rfidUid);
            Student student = null;
            if (user.isStudent()) {
                student = userService.getStudentInfo(user.getUserId());
            }
            
            // Determine action
            String action = record.hasTimeOut() ? "TIME OUT" : "TIME IN";
            
            // Show success
            showSuccess(user, student, record, action);
            
            // Send email notification
            if (emailService.isConfigured()) {
                emailService.sendAttendanceNotification(user, student, record, action);
            }
            
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database error: " + e.getMessage());
        }
    }
    
    private void showSuccess(User user, Student student, AttendanceRecord record, String action) {
        statusLabel.setText("✓ " + action + " RECORDED");
        statusLabel.setForeground(Constants.DARK_GOLD);
        
        clearProfile();
        
        try {
            // Get total days present
            int totalDays = attendanceService.getTotalDaysPresent(user.getUserId());
            
            // Get today's complete info
            Connection conn = DatabaseManager.getConnection();
            String sql = "SELECT time_in, time_out FROM attendance WHERE user_id = ? AND date = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, user.getUserId());
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            ResultSet rs = stmt.executeQuery();
            
            String timeIn = "";
            String timeOut = "";
            if (rs.next()) {
                Time tin = rs.getTime("time_in");
                Time tout = rs.getTime("time_out");
                timeIn = tin != null ? tin.toString() : "";
                timeOut = tout != null ? tout.toString() : "";
            }
            conn.close();
            
            // Display profile
            displayProfile(user, student, timeIn, timeOut, totalDays, record);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Auto-clear after 5 seconds
        Timer timer = new Timer(Constants.Timers.SUCCESS_MESSAGE_DURATION, e -> {
            statusLabel.setText(Constants.Messages.SCAN_PROMPT);
            statusLabel.setForeground(Constants.MAROON);
            clearProfile();
            ((Timer)e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void showError(String message) {
        statusLabel.setText("✗ " + message);
        statusLabel.setForeground(Color.RED);
        clearProfile();
        
        Timer timer = new Timer(Constants.Timers.ERROR_MESSAGE_DURATION, e -> {
            statusLabel.setText(Constants.Messages.SCAN_PROMPT);
            statusLabel.setForeground(Constants.MAROON);
            ((Timer)e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void clearProfile() {
        profilePanel.removeAll();
        profilePanel.revalidate();
        profilePanel.repaint();
    }
    
    private void displayProfile(User user, Student student, String timeIn, String timeOut, 
                                int totalDays, AttendanceRecord record) {
        profilePanel.removeAll();
        profilePanel.setLayout(new BorderLayout(5, 5));
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        
        // Time IN panel
        JPanel leftPanel = createTimePanel("TIME IN", timeIn, !timeIn.isEmpty());
        
        // User info panel
        JPanel centerPanel = createUserInfoPanel(user, student, timeIn, timeOut, totalDays, record);
        
        // Time OUT panel
        JPanel rightPanel = createTimePanel("TIME OUT", timeOut, !timeOut.isEmpty());
        
        mainPanel.add(leftPanel);
        mainPanel.add(centerPanel);
        mainPanel.add(rightPanel);
        
        profilePanel.add(mainPanel, BorderLayout.CENTER);
        profilePanel.revalidate();
        profilePanel.repaint();
    }
    
    private JPanel createTimePanel(String title, String time, boolean isLogged) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Constants.MAROON, 3),
            title,
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            Constants.MAROON
        ));
        
        String displayTime = time.isEmpty() ? "--:--:-- --" : TimeFormatter.to12HourFormat(time);
        
        JLabel timeLabel = new JLabel(displayTime);
        timeLabel.setFont(new Font("Monospaced", Font.BOLD, 28));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timeLabel.setForeground(Constants.MAROON);
        
        JLabel statusLabel = new JLabel(isLogged ? "Logged" : "Pending");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setForeground(isLogged ? Constants.DARK_GOLD : Color.GRAY);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(Box.createVerticalGlue());
        panel.add(timeLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(statusLabel);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private JPanel createUserInfoPanel(User user, Student student, String timeIn, String timeOut,
                                       int totalDays, AttendanceRecord record) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Constants.MAROON, 3),
            "USER INFORMATION",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            Constants.MAROON
        ));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        // Photo
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        photoPanel.setBackground(Color.WHITE);
        
        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(Constants.UIDimensions.PHOTO_SIZE, 
                                                   Constants.UIDimensions.PHOTO_SIZE));
        photoLabel.setBorder(BorderFactory.createLineBorder(Constants.MAROON, 2));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (user.getPhotoPath() != null && new File(user.getPhotoPath()).exists()) {
            ImageIcon icon = new ImageIcon(user.getPhotoPath());
            Image img = icon.getImage().getScaledInstance(
                Constants.UIDimensions.PHOTO_DISPLAY_SIZE, 
                Constants.UIDimensions.PHOTO_DISPLAY_SIZE, 
                Image.SCALE_SMOOTH
            );
            photoLabel.setIcon(new ImageIcon(img));
        } else {
            photoLabel.setText("No Photo");
            photoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        }
        
        photoPanel.add(photoLabel);
        contentPanel.add(photoPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Role label
        String roleText = user.getRole().toUpperCase();
        if (student != null) {
            roleText += " (" + student.getClassType().toUpperCase() + ")";
        }
        JLabel roleLabel = new JLabel(roleText);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        roleLabel.setForeground(Constants.MAROON);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(roleLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 6));
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.setBackground(Color.WHITE);
        
        addInfoRow(infoPanel, "Name   :", user.getFullName());
        addInfoRow(infoPanel, "ID     :", user.getUserCode());
        addInfoRow(infoPanel, "Status :", record.getStatus());
        
        String todayStatus = "IN " + (!timeIn.isEmpty() ? "✓" : "✗") + 
                           " | OUT " + (!timeOut.isEmpty() ? "✓" : "✗");
        addInfoRow(infoPanel, "Today  :", todayStatus);
        addInfoRow(infoPanel, "Total Days Present :", String.valueOf(totalDays));
        
        if (student != null) {
            addInfoRow(infoPanel, "Grade/Section :", student.getGradeSection());
        }
        
        if (record.getLateMinutes() > 0) {
            addInfoRow(infoPanel, "Late By :", record.getLateMinutes() + " mins");
        }
        if (record.getEarlyOutMinutes() > 0) {
            addInfoRow(infoPanel, "Early Out :", record.getEarlyOutMinutes() + " mins");
        }
        
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalGlue());
        
        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }
    
    private void addInfoRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        rowPanel.setBackground(Color.WHITE);
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Monospaced", Font.BOLD, 14));
        labelLbl.setPreferredSize(new Dimension(150, 20));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        
        rowPanel.add(labelLbl);
        rowPanel.add(valueLbl);
        panel.add(rowPanel);
    }
    
    private void openAdminPanel() {
        SwingUtilities.invokeLater(() -> {
            AdminPanel adminPanel = new AdminPanel();
            adminPanel.setVisible(true);
        });
    }
}