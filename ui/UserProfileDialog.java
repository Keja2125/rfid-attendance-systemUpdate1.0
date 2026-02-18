package ui;

import database.DatabaseManager;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;
import util.*;

public class UserProfileDialog extends JDialog {
    
    private UserService userService;
    private int userId;
    private User user;
    private Student student;
    
    private JLabel photoLabel;
    private JPanel infoPanel;
    private JPanel statsPanel;
    private DefaultTableModel attendanceTableModel;
    private JTable attendanceTable;
    
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    
    private int totalPresent = 0;
    private int totalAbsent = 0;
    private int totalLate = 0;
    private int totalEarlyOut = 0;
    private int totalWeekdaysInRange = 0;
    
    public UserProfileDialog(Frame parent, int userId) {
        super(parent, "User Profile", true);
        this.userId = userId;
        this.userService = new UserService();
        
        setSize(1100, 750);
        setLocationRelativeTo(parent);
        
        try {
            user = userService.getUserById(userId);
            if (user.isStudent()) {
                student = userService.getStudentInfo(userId);
            }
            setupUI();
            loadAttendanceHistory();
            updateStatistics();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading user: " + e.getMessage());
            dispose();
        }
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.MAROON);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("USER PROFILE & ATTENDANCE HISTORY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Constants.GOLDEN_YELLOW);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Constants.MAROON, 2),
            "User Information",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            Constants.MAROON
        ));
        
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(200, 200));
        photoLabel.setMaximumSize(new Dimension(200, 200));
        photoLabel.setBorder(BorderFactory.createLineBorder(Constants.MAROON, 2));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        if (user.getPhotoPath() != null && new File(user.getPhotoPath()).exists()) {
            ImageIcon icon = new ImageIcon(user.getPhotoPath());
            Image img = icon.getImage().getScaledInstance(190, 190, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(img));
        } else {
            photoLabel.setText("No Photo");
            photoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        }
        
        userInfoPanel.add(Box.createVerticalStrut(10));
        userInfoPanel.add(photoLabel);
        userInfoPanel.add(Box.createVerticalStrut(15));
        
        infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(0, 1, 5, 8));
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        addInfoRow("User ID:", user.getUserCode());
        addInfoRow("RFID UID:", user.getRfidUid());
        addInfoRow("Full Name:", user.getFullName());
        addInfoRow("Role:", user.getRole().toUpperCase());
        addInfoRow("Status:", user.getStatus());
        
        if (student != null) {
            addInfoRow("Grade:", student.getGrade());
            addInfoRow("Section:", student.getSection());
            addInfoRow("Class Type:", student.getClassType().toUpperCase());
        }
        
        String email = user.getParentEmail() != null ? user.getParentEmail() : "Not set";
        addInfoRow("Email:", email);
        
        String birthday = user.getBirthday() != null ? user.getBirthday().toString() : "Not set";
        addInfoRow("Birthday:", birthday);
        
        userInfoPanel.add(infoPanel);
        userInfoPanel.add(Box.createVerticalStrut(10));
        
        leftPanel.add(userInfoPanel);
        leftPanel.add(Box.createVerticalStrut(10));
        
        statsPanel = new JPanel();
        statsPanel.setLayout(new GridLayout(0, 1, 5, 8));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204), 2),
            "Attendance Statistics",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(0, 102, 204)
        ));
        statsPanel.setBackground(new Color(240, 248, 255));
        
        leftPanel.add(statsPanel);
        leftPanel.add(Box.createVerticalGlue());
        
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Constants.MAROON, 2),
            "Attendance History",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            Constants.MAROON
        ));
        
        JPanel filterPanel = createFilterPanel();
        rightPanel.add(filterPanel, BorderLayout.NORTH);
        
        String[] columns = {"Date", "Time In", "Time Out", "Status", "Late (mins)", "Early Out (mins)", "Total Hours"};
        attendanceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        attendanceTable = new JTable(attendanceTableModel);
        attendanceTable.setFont(new Font("Arial", Font.PLAIN, 12));
        attendanceTable.setRowHeight(25);
        attendanceTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        attendanceTable.setDefaultRenderer(Object.class, new AttendanceTableCellRenderer());
        
        attendanceTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = attendanceTable.getSelectedRow();
                    if (row >= 0) {
                        showAttendanceDetails(row);
                    }
                }
            }
        });
        
        rightPanel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton exportButton = new JButton("Export to CSV");
        exportButton.addActionListener(e -> exportAttendance());
        buttonPanel.add(exportButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            loadAttendanceHistory();
            updateStatistics();
        });
        buttonPanel.add(refreshButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(320);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(Color.WHITE);
        
        SpinnerDateModel startModel = new SpinnerDateModel();
        startDateSpinner = new JSpinner(startModel);
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));
        startDateSpinner.setPreferredSize(new Dimension(120, 25));
        
        SpinnerDateModel endModel = new SpinnerDateModel();
        endDateSpinner = new JSpinner(endModel);
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));
        endDateSpinner.setPreferredSize(new Dimension(120, 25));
        
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        startDateSpinner.setValue(java.sql.Date.valueOf(oneYearAgo));
        endDateSpinner.setValue(java.sql.Date.valueOf(LocalDate.now()));
        
        JButton filterBtn = new JButton("Apply Filter");
        filterBtn.addActionListener(e -> {
            loadAttendanceHistory();
            updateStatistics();
        });
        
        panel.add(new JLabel("From:"));
        panel.add(startDateSpinner);
        panel.add(new JLabel("To:"));
        panel.add(endDateSpinner);
        panel.add(filterBtn);
        
        return panel;
    }
    
    private void addInfoRow(String label, String value) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.BOLD, 13));
        labelLbl.setPreferredSize(new Dimension(100, 20));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        
        rowPanel.add(labelLbl);
        rowPanel.add(valueLbl);
        infoPanel.add(rowPanel);
    }
    
    private void addStatRow(String label, String value, Color valueColor) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        rowPanel.setOpaque(false);
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.BOLD, 13));
        labelLbl.setPreferredSize(new Dimension(140, 22));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.BOLD, 14));
        valueLbl.setForeground(valueColor);
        
        rowPanel.add(labelLbl);
        rowPanel.add(valueLbl);
        statsPanel.add(rowPanel);
    }
    
    private void updateStatistics() {
        statsPanel.removeAll();
        
        int totalDays = totalWeekdaysInRange;
        double attendanceRate = totalDays > 0 ? (totalPresent * 100.0 / totalDays) : 0.0;
        
        Color rateColor;
        if (attendanceRate >= 90) {
            rateColor = new Color(0, 153, 0);
        } else if (attendanceRate >= 75) {
            rateColor = new Color(255, 153, 0);
        } else {
            rateColor = new Color(204, 0, 0);
        }
        
        addStatRow("Days Present:", String.valueOf(totalPresent), new Color(0, 153, 0));
        addStatRow("Days Absent:", String.valueOf(totalAbsent), new Color(204, 0, 0));
        addStatRow("Attendance Rate:", String.format("%.1f%%", attendanceRate), rateColor);
        addStatRow("Times Late:", String.valueOf(totalLate), new Color(255, 102, 0));
        addStatRow("Early Outs:", String.valueOf(totalEarlyOut), new Color(153, 51, 0));
        addStatRow("Total Weekdays:", String.valueOf(totalWeekdaysInRange), Color.GRAY);
        
        statsPanel.revalidate();
        statsPanel.repaint();
    }
    
    private void loadAttendanceHistory() {
        attendanceTableModel.setRowCount(0);
        
        totalPresent = 0;
        totalAbsent = 0;
        totalLate = 0;
        totalEarlyOut = 0;
        
        java.util.Date startUtil = (java.util.Date) startDateSpinner.getValue();
        java.util.Date endUtil = (java.util.Date) endDateSpinner.getValue();
        LocalDate startDate = new java.sql.Date(startUtil.getTime()).toLocalDate();
        LocalDate endDate = new java.sql.Date(endUtil.getTime()).toLocalDate();
        
        totalWeekdaysInRange = countWeekdays(startDate, endDate);
        
        try {
            Connection conn = DatabaseManager.getConnection();
            String sql = "SELECT * FROM attendance WHERE user_id = ? AND date BETWEEN ? AND ? ORDER BY date DESC, time_in DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Date date = rs.getDate("date");
                Time timeIn = rs.getTime("time_in");
                Time timeOut = rs.getTime("time_out");
                
                String status = "-";
                int lateMinutes = 0;
                int earlyOutMinutes = 0;
                
                if (DatabaseManager.columnExists(conn, "attendance", "status")) {
                    status = rs.getString("status");
                    if (status == null) status = "-";
                    lateMinutes = rs.getInt("late_minutes");
                    earlyOutMinutes = rs.getInt("early_out_minutes");
                }
                
                if (timeIn != null) {
                    totalPresent++;
                    if (lateMinutes > 0) totalLate++;
                    if (earlyOutMinutes > 0) totalEarlyOut++;
                }
                
                String timeInStr = timeIn != null ? TimeFormatter.to12HourFormat(timeIn.toLocalTime()) : "-";
                String timeOutStr = timeOut != null ? TimeFormatter.to12HourFormat(timeOut.toLocalTime()) : "-";
                
                String totalHours = "-";
                if (timeIn != null && timeOut != null) {
                    LocalTime localTimeIn = timeIn.toLocalTime();
                    LocalTime localTimeOut = timeOut.toLocalTime();
                    totalHours = TimeFormatter.calculateTotalHours(localTimeIn, localTimeOut);
                }
                
                Object[] row = {
                    date,
                    timeInStr,
                    timeOutStr,
                    status,
                    lateMinutes > 0 ? lateMinutes : "-",
                    earlyOutMinutes > 0 ? earlyOutMinutes : "-",
                    totalHours
                };
                attendanceTableModel.addRow(row);
            }
            
            totalAbsent = Math.max(0, totalWeekdaysInRange - totalPresent);
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading attendance: " + e.getMessage());
        }
    }
    
    private int countWeekdays(LocalDate start, LocalDate end) {
        int count = 0;
        LocalDate current = start;
        while (!current.isAfter(end)) {
            DayOfWeek day = current.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                count++;
            }
            current = current.plusDays(1);
        }
        return count;
    }
    
    private class AttendanceTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                Object statusVal = table.getValueAt(row, 3);
                Object lateVal = table.getValueAt(row, 4);
                Object earlyOutVal = table.getValueAt(row, 5);
                
                if (statusVal != null && statusVal.toString().contains("Absent")) {
                    c.setBackground(Constants.ABSENT_BACKGROUND);
                } else if (lateVal != null && !lateVal.equals("-")) {
                    c.setBackground(Constants.LATE_BACKGROUND);
                } else if (earlyOutVal != null && !earlyOutVal.equals("-")) {
                    c.setBackground(Constants.EARLY_OUT_BACKGROUND);
                } else {
                    c.setBackground(Constants.NORMAL_BACKGROUND);
                }
            } else {
                c.setBackground(table.getSelectionBackground());
            }
            
            return c;
        }
    }
    
    private void showAttendanceDetails(int row) {
        Date date = (Date) attendanceTableModel.getValueAt(row, 0);
        String timeIn = (String) attendanceTableModel.getValueAt(row, 1);
        String timeOut = (String) attendanceTableModel.getValueAt(row, 2);
        String status = (String) attendanceTableModel.getValueAt(row, 3);
        Object late = attendanceTableModel.getValueAt(row, 4);
        Object earlyOut = attendanceTableModel.getValueAt(row, 5);
        String totalHours = (String) attendanceTableModel.getValueAt(row, 6);
        
        StringBuilder details = new StringBuilder();
        details.append("Attendance Details\n");
        details.append("===================================\n\n");
        details.append("Date: ").append(date).append("\n");
        details.append("Time In: ").append(timeIn).append("\n");
        details.append("Time Out: ").append(timeOut).append("\n");
        details.append("Status: ").append(status).append("\n");
        
        if (!late.equals("-")) {
            details.append("Late by: ").append(late).append(" minutes\n");
        }
        if (!earlyOut.equals("-")) {
            details.append("Early out by: ").append(earlyOut).append(" minutes\n");
        }
        
        details.append("Total Hours: ").append(totalHours).append("\n");
        
        JOptionPane.showMessageDialog(this, details.toString(), 
                                     "Attendance Record Details", 
                                     JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exportAttendance() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Attendance Report");
        fileChooser.setSelectedFile(new File(user.getFullName().replace(" ", "_") + "_attendance.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("ATTENDANCE REPORT");
                writer.println("User: " + user.getFullName());
                writer.println("ID: " + user.getUserCode());
                writer.println("Date Range: " + startDateSpinner.getValue() + " to " + endDateSpinner.getValue());
                writer.println("Generated: " + LocalDate.now());
                writer.println();
                
                writer.println("STATISTICS");
                writer.println("Days Present: " + totalPresent);
                writer.println("Days Absent: " + totalAbsent);
                writer.println("Total Weekdays in Range: " + totalWeekdaysInRange);
                int totalDays = totalWeekdaysInRange;
                double attendanceRate = totalDays > 0 ? (totalPresent * 100.0 / totalDays) : 0.0;
                writer.println("Attendance Rate: " + String.format("%.1f%%", attendanceRate));
                writer.println("Times Late: " + totalLate);
                writer.println("Early Outs: " + totalEarlyOut);
                writer.println();
                
                writer.println("Date,Time In,Time Out,Status,Late (mins),Early Out (mins),Total Hours");
                
                for (int i = 0; i < attendanceTableModel.getRowCount(); i++) {
                    for (int j = 0; j < attendanceTableModel.getColumnCount(); j++) {
                        Object value = attendanceTableModel.getValueAt(i, j);
                        writer.print(value);
                        if (j < attendanceTableModel.getColumnCount() - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this, "Attendance exported successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error exporting: " + e.getMessage());
            }
        }
    }
}