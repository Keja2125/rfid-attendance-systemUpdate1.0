package ui;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;
import util.*;

/**
 * Admin panel for user management and system configuration.
 * Provides user CRUD operations, attendance logs, and email management.
 */
public class AdminPanel extends JFrame {
    
    private UserService userService;
    private JTabbedPane tabbedPane;
    private DefaultTableModel tableModel;
    private JTable userTable;
    private JTextField searchField;
    
    public AdminPanel() {
        userService = new UserService();
        
        setTitle("Admin Panel - SNLC Attendance System");
        setSize(Constants.UIDimensions.ADMIN_PANEL_WIDTH, Constants.UIDimensions.ADMIN_PANEL_HEIGHT);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        setupAdminUI();
        loadUsers();
    }
    
    private void setupAdminUI() {
        tabbedPane = new JTabbedPane();
        
        // Tab 1: User Management
        JPanel userPanel = new JPanel(new BorderLayout(10, 10));
        userPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchField.addActionListener(e -> searchUsers());
        searchPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchUsers());
        searchPanel.add(searchButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadUsers());
        searchPanel.add(refreshButton);
        
        JButton addButton = new JButton("Add User");
        addButton.addActionListener(e -> openAddUserDialog());
        searchPanel.add(addButton);
        
        // ✅ ADD MULTIPLE USERS BUTTON
        JButton addMultipleButton = new JButton("Add Multiple Users");
        addMultipleButton.setBackground(new Color(0, 102, 204)); // Blue background
        addMultipleButton.setForeground(Color.WHITE);
        addMultipleButton.setFont(new Font("Arial", Font.BOLD, 12));
        addMultipleButton.setFocusPainted(false);
        addMultipleButton.addActionListener(e -> openBulkImportDialog());
        searchPanel.add(addMultipleButton);
        
        JButton viewEmailLogButton = new JButton("View Email Log");
        viewEmailLogButton.addActionListener(e -> viewEmailLog());
        searchPanel.add(viewEmailLogButton);
        
        userPanel.add(searchPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "RFID UID", "Name", "Role", "Class Type", "Status", 
                           "Email", "Grade", "Section", "Birthday"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFont(new Font("Arial", Font.PLAIN, 12));
        userTable.setRowHeight(25);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Double-click to view profile
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = userTable.getSelectedRow();
                    if (row >= 0) {
                        int userId = (int) tableModel.getValueAt(row, 0);
                        openUserProfile(userId);
                    }
                }
            }
        });
        
        // Context menu
        JPopupMenu contextMenu = new JPopupMenu();
        
        JMenuItem viewProfileItem = new JMenuItem("View Profile & Attendance");
        viewProfileItem.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row >= 0) {
                int userId = (int) tableModel.getValueAt(row, 0);
                openUserProfile(userId);
            }
        });
        contextMenu.add(viewProfileItem);
        
        JMenuItem editItem = new JMenuItem("Edit User");
        editItem.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row >= 0) {
                int userId = (int) tableModel.getValueAt(row, 0);
                openEditUserDialog(userId);
            }
        });
        contextMenu.add(editItem);
        
        JMenuItem deleteItem = new JMenuItem("Delete User");
        deleteItem.addActionListener(e -> deleteSelectedUser());
        contextMenu.add(deleteItem);
        
        userTable.setComponentPopupMenu(contextMenu);
        
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        tabbedPane.addTab("User Management", userPanel);
        
        // Tab 2: Attendance Log
        JPanel attendancePanel = new JPanel(new BorderLayout());
        JButton viewLogsButton = new JButton("View Attendance Logs");
        viewLogsButton.setFont(new Font("Arial", Font.BOLD, 16));
        viewLogsButton.addActionListener(e -> openAttendanceLog());
        attendancePanel.add(viewLogsButton, BorderLayout.CENTER);
        tabbedPane.addTab("Attendance", attendancePanel);
        
        add(tabbedPane);
    }
    
    public void loadUsers() {
        tableModel.setRowCount(0);
        
        try {
            List<User> users = userService.getAllUsers();
            
            for (User user : users) {
                Student student = null;
                if (user.isStudent()) {
                    student = userService.getStudentInfo(user.getUserId());
                }
                
                String classType = student != null ? student.getClassType() : "-";
                String grade = student != null ? student.getGrade() : "-";
                String section = student != null ? student.getSection() : "-";
                String email = user.getParentEmail() != null ? user.getParentEmail() : "-";
                String birthday = user.getBirthday() != null ? user.getBirthday().toString() : "-";
                
                Object[] row = {
                    user.getUserId(),
                    user.getRfidUid(), // ✅ Show full RFID instead of masked version
                    user.getFullName(),
                    user.getRole(),
                    classType,
                    user.getStatus(),
                    email,
                    grade,
                    section,
                    birthday
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
        }
    }
    
    private void searchUsers() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadUsers();
            return;
        }
        
        tableModel.setRowCount(0);
        
        try {
            List<User> users = userService.searchUsers(searchText);
            
            for (User user : users) {
                Student student = null;
                if (user.isStudent()) {
                    student = userService.getStudentInfo(user.getUserId());
                }
                
                String classType = student != null ? student.getClassType() : "-";
                String grade = student != null ? student.getGrade() : "-";
                String section = student != null ? student.getSection() : "-";
                String email = user.getParentEmail() != null ? user.getParentEmail() : "-";
                String birthday = user.getBirthday() != null ? user.getBirthday().toString() : "-";
                
                Object[] row = {
                    user.getUserId(),
                    user.getRfidUid(), // ✅ Show full RFID instead of masked version
                    user.getFullName(),
                    user.getRole(),
                    classType,
                    user.getStatus(),
                    email,
                    grade,
                    section,
                    birthday
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching users: " + e.getMessage());
        }
    }
    
    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete!");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete " + name + "?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userService.deleteUser(userId);
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                loadUsers();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
            }
        }
    }
    
    private void openAddUserDialog() {
        AddEditUserDialog dialog = new AddEditUserDialog(this, -1);
        dialog.setVisible(true);
    }
    
    private void openEditUserDialog(int userId) {
        AddEditUserDialog dialog = new AddEditUserDialog(this, userId);
        dialog.setVisible(true);
    }
    
    // ✅ OPEN BULK IMPORT DIALOG
    private void openBulkImportDialog() {
        BulkImportDialog dialog = new BulkImportDialog(this);
        dialog.setVisible(true);
    }
    
    private void openAttendanceLog() {
        AttendanceLogDialog logDialog = new AttendanceLogDialog(this);
        logDialog.setVisible(true);
    }
    
    private void openUserProfile(int userId) {
        UserProfileDialog profileDialog = new UserProfileDialog(this, userId);
        profileDialog.setVisible(true);
    }
    
    private void viewEmailLog() {
        try {
            File logFile = new File(Constants.EMAIL_LOG_FILE);
            if (!logFile.exists()) {
                JOptionPane.showMessageDialog(this, "No email log file found.");
                return;
            }
            
            StringBuilder content = new StringBuilder();
            content.append("📧 EMAIL NOTIFICATION LOG\n");
            content.append("=================================\n\n");
            
            java.util.List<String> lines = Files.readAllLines(logFile.toPath());
            for (String line : lines) {
                content.append(line).append("\n");
            }
            
            JTextArea textArea = new JTextArea(content.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false);
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(800, 600));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Email Notification Log", 
                                         JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error reading email log: " + e.getMessage());
        }
    }
}