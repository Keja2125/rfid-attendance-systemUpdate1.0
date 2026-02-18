package ui;

import database.DatabaseManager;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.util.List;
import javax.swing.*;
import model.*;
import service.*;
import util.*;

public class AttendanceLogDialog extends JDialog {
    
    private UserService userService;
    private JPanel cardsPanel;
    private JTextField searchField;
    private JComboBox<String> roleFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> classTypeFilter;
    private JFrame parentFrame;
    
    public AttendanceLogDialog(JFrame parent) {
        super(parent, "Attendance Overview - User Profiles", true);
        this.userService = new UserService();
        this.parentFrame = parent;
        
        setSize(1400, 800);
        setLocationRelativeTo(parent);
        
        setupUI();
        loadUserCards();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.MAROON);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("📊 ATTENDANCE OVERVIEW - USER PROFILES", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Constants.GOLDEN_YELLOW);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(new Color(245, 245, 245));
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, Constants.MAROON),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        filterPanel.add(new JLabel("🔍 Search:"));
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadUserCards();
            }
        });
        filterPanel.add(searchField);
        
        filterPanel.add(new JLabel("👤 Role:"));
        String[] roles = {"All Roles", "Students", "Teachers", "Admins"};
        roleFilter = new JComboBox<>(roles);
        roleFilter.addActionListener(e -> loadUserCards());
        filterPanel.add(roleFilter);
        
        filterPanel.add(new JLabel("📍 Status:"));
        String[] statuses = {"All Status", "Active", "Inactive"};
        statusFilter = new JComboBox<>(statuses);
        statusFilter.addActionListener(e -> loadUserCards());
        filterPanel.add(statusFilter);
        
        filterPanel.add(new JLabel("⏰ Class:"));
        String[] classTypes = {"All Classes", "Morning", "Afternoon"};
        classTypeFilter = new JComboBox<>(classTypes);
        classTypeFilter.addActionListener(e -> loadUserCards());
        filterPanel.add(classTypeFilter);
        
        JButton refreshButton = new JButton("🔄 Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadUserCards());
        filterPanel.add(refreshButton);
        
        add(filterPanel, BorderLayout.NORTH);
        
        cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 4, 15, 15));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        cardsPanel.setBackground(new Color(250, 250, 250));
        
        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 13));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadUserCards() {
        cardsPanel.removeAll();
        
        try {
            List<User> users = userService.getAllUsers();
            
            String searchText = searchField.getText().trim().toLowerCase();
            String selectedRole = (String) roleFilter.getSelectedItem();
            String selectedStatus = (String) statusFilter.getSelectedItem();
            String selectedClassType = (String) classTypeFilter.getSelectedItem();
            
            for (User user : users) {
                if (!searchText.isEmpty() && 
                    !user.getFullName().toLowerCase().contains(searchText) &&
                    !user.getRfidUid().toLowerCase().contains(searchText)) {
                    continue;
                }
                
                if (!selectedRole.equals("All Roles")) {
                    String roleMatch = selectedRole.substring(0, selectedRole.length() - 1).toLowerCase();
                    if (!user.getRole().toLowerCase().equals(roleMatch)) {
                        continue;
                    }
                }
                
                if (!selectedStatus.equals("All Status")) {
                    if (!user.getStatus().equalsIgnoreCase(selectedStatus)) {
                        continue;
                    }
                }
                
                if (!selectedClassType.equals("All Classes") && user.isStudent()) {
                    Student student = userService.getStudentInfo(user.getUserId());
                    if (student != null) {
                        if (!student.getClassType().equalsIgnoreCase(selectedClassType)) {
                            continue;
                        }
                    }
                }
                
                JPanel card = createUserCard(user);
                cardsPanel.add(card);
            }
            
            if (cardsPanel.getComponentCount() == 0) {
                JLabel noResults = new JLabel("No users found matching the filters", SwingConstants.CENTER);
                noResults.setFont(new Font("Arial", Font.ITALIC, 16));
                noResults.setForeground(Color.GRAY);
                cardsPanel.setLayout(new BorderLayout());
                cardsPanel.add(noResults, BorderLayout.CENTER);
            }
            
            cardsPanel.revalidate();
            cardsPanel.repaint();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
        }
    }
    
    private JPanel createUserCard(User user) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(280, 220));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        AttendanceStats stats = getAttendanceStats(user.getUserId());
        
        JPanel topSection = new JPanel(new BorderLayout(10, 5));
        topSection.setOpaque(false);
        
        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(80, 80));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setBorder(BorderFactory.createLineBorder(Constants.MAROON, 2));
        
        if (user.getPhotoPath() != null && new File(user.getPhotoPath()).exists()) {
            ImageIcon icon = new ImageIcon(user.getPhotoPath());
            Image img = icon.getImage().getScaledInstance(76, 76, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(img));
        } else {
            photoLabel.setText("No Photo");
            photoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        }
        
        topSection.add(photoLabel, BorderLayout.WEST);
        
        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(truncateName(user.getFullName(), 18));
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setToolTipText(user.getFullName());
        
        JLabel roleLabel = new JLabel(user.getRole().toUpperCase());
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        roleLabel.setForeground(getRoleColor(user.getRole()));
        
        JLabel idLabel = new JLabel("ID: " + user.getUserCode());
        idLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        idLabel.setForeground(Color.GRAY);
        
        namePanel.add(nameLabel);
        namePanel.add(Box.createVerticalStrut(3));
        namePanel.add(roleLabel);
        namePanel.add(Box.createVerticalStrut(2));
        namePanel.add(idLabel);
        
        topSection.add(namePanel, BorderLayout.CENTER);
        card.add(topSection, BorderLayout.NORTH);
        
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 8, 5));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        addStatRow(statsPanel, "✓ Present:", String.valueOf(stats.daysPresent), new Color(0, 153, 0));
        addStatRow(statsPanel, "✗ Absent:", String.valueOf(stats.daysAbsent), new Color(204, 0, 0));
        addStatRow(statsPanel, "⏰ Late:", String.valueOf(stats.timesLate), new Color(255, 153, 0));
        addStatRow(statsPanel, "⏱ Early Out:", String.valueOf(stats.earlyOuts), new Color(153, 51, 0));
        addStatRow(statsPanel, "📈 Rate:", String.format("%.1f%%", stats.attendanceRate), getAttendanceColor(stats.attendanceRate));
        addStatRow(statsPanel, "📅 Last:", stats.lastAttendance, Color.DARK_GRAY);
        
        card.add(statsPanel, BorderLayout.CENTER);
        
        JPanel bottomSection = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bottomSection.setOpaque(false);
        
        JLabel statusBadge = new JLabel(user.getStatus().toUpperCase());
        statusBadge.setFont(new Font("Arial", Font.BOLD, 10));
        statusBadge.setOpaque(true);
        statusBadge.setBackground(user.getStatus().equalsIgnoreCase("active") ? 
            new Color(0, 153, 51) : new Color(153, 153, 153));
        statusBadge.setForeground(Color.WHITE);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        
        bottomSection.add(statusBadge);
        
        try {
            if (user.isStudent()) {
                Student student = userService.getStudentInfo(user.getUserId());
                if (student != null) {
                    JLabel gradeLabel = new JLabel(student.getGrade() + " - " + student.getSection());
                    gradeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                    gradeLabel.setForeground(Color.DARK_GRAY);
                    bottomSection.add(gradeLabel);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        
        card.add(bottomSection, BorderLayout.SOUTH);
        
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openUserProfile(user.getUserId());
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 250, 255));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Constants.MAROON, 2, true),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });
        
        return card;
    }
    
    private void addStatRow(JPanel panel, String label, String value, Color valueColor) {
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.BOLD, 12));
        valueLbl.setForeground(valueColor);
        
        panel.add(labelLbl);
        panel.add(valueLbl);
    }
    
    private AttendanceStats getAttendanceStats(int userId) {
        AttendanceStats stats = new AttendanceStats();
        
        try {
            Connection conn = DatabaseManager.getConnection();
            String sql = "SELECT * FROM attendance WHERE user_id = ? ORDER BY date DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            boolean hasLast = false;
            while (rs.next()) {
                Time timeIn = rs.getTime("time_in");
                
                if (timeIn != null) {
                    stats.daysPresent++;
                    
                    if (!hasLast) {
                        java.sql.Date lastDate = rs.getDate("date");
                        stats.lastAttendance = lastDate != null ? lastDate.toString() : "Never";
                        hasLast = true;
                    }
                    
                    if (DatabaseManager.columnExists(conn, "attendance", "late_minutes")) {
                        int lateMinutes = rs.getInt("late_minutes");
                        if (lateMinutes > 0) stats.timesLate++;
                        
                        int earlyOut = rs.getInt("early_out_minutes");
                        if (earlyOut > 0) stats.earlyOuts++;
                    }
                }
            }
            
            if (!hasLast) {
                stats.lastAttendance = "Never";
            }
            
            stats.daysAbsent = Math.max(0, stats.daysPresent / 5);
            
            int totalDays = stats.daysPresent + stats.daysAbsent;
            stats.attendanceRate = totalDays > 0 ? (stats.daysPresent * 100.0 / totalDays) : 0.0;
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return stats;
    }
    
    private String truncateName(String name, int maxLength) {
        if (name.length() <= maxLength) {
            return name;
        }
        return name.substring(0, maxLength) + "...";
    }
    
    private Color getRoleColor(String role) {
        switch (role.toLowerCase()) {
            case "student": return new Color(0, 102, 204);
            case "teacher": return new Color(153, 51, 102);
            case "admin": return new Color(204, 51, 0);
            default: return Color.DARK_GRAY;
        }
    }
    
    private Color getAttendanceColor(double rate) {
        if (rate >= 90) return new Color(0, 153, 0);
        if (rate >= 75) return new Color(255, 153, 0);
        return new Color(204, 0, 0);
    }
    
    private void openUserProfile(int userId) {
        UserProfileDialog profileDialog = new UserProfileDialog(parentFrame, userId);
        profileDialog.setVisible(true);
        loadUserCards();
    }
    
    private static class AttendanceStats {
        int daysPresent = 0;
        int daysAbsent = 0;
        int timesLate = 0;
        int earlyOuts = 0;
        double attendanceRate = 0.0;
        String lastAttendance = "Never";
    }
}