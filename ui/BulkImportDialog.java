package ui;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.io.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;
import util.*;

/**
 * Dialog for bulk importing users from CSV file.
 * Provides CSV template download, drag-and-drop, and import validation.
 */
public class BulkImportDialog extends JDialog {
    
    private AdminPanel parentPanel;
    private UserService userService;
    private DefaultTableModel previewTableModel;
    private JTable previewTable;
    private JLabel fileLabel;
    private JButton importButton;
    private File selectedFile;
    private JPanel dropZone;
    
    private List<UserImportRow> importData;
    
    public BulkImportDialog(AdminPanel parent) {
        super(parent, "Add Multiple Users - Bulk Import", true);
        this.parentPanel = parent;
        this.userService = new UserService();
        this.importData = new ArrayList<>();
        
        setSize(1100, 700);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        setupUI();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.MAROON);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("BULK IMPORT USERS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Constants.GOLDEN_YELLOW);
        
        // Download Template Button (Top Right)
        JButton downloadTemplateButton = new JButton("📥 Download CSV Template");
        downloadTemplateButton.setBackground(Constants.DARK_GOLD);
        downloadTemplateButton.setForeground(Color.WHITE);
        downloadTemplateButton.setFont(new Font("Arial", Font.BOLD, 12));
        downloadTemplateButton.setFocusPainted(false);
        downloadTemplateButton.addActionListener(e -> downloadTemplate());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(downloadTemplateButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        // Top Section: Instructions + Drop Zone
        JPanel topSection = new JPanel(new GridLayout(1, 2, 10, 0));
        
        // Instructions Panel (Left)
        JPanel instructionsPanel = new JPanel(new BorderLayout());
        instructionsPanel.setBorder(BorderFactory.createTitledBorder("Instructions"));
        
        JTextArea instructions = new JTextArea();
        instructions.setEditable(false);
        instructions.setBackground(new Color(255, 255, 230));
        instructions.setFont(new Font("Arial", Font.PLAIN, 11));
        instructions.setText(
            "📋 HOW TO IMPORT:\n\n" +
            "1. Click 'Download CSV Template'\n" +
            "2. Fill in your user data\n" +
            "3. Drag & drop CSV file OR\n" +
            "   click 'Browse' to select\n" +
            "4. Review preview below\n" +
            "5. Click 'Import Users'\n\n" +
            "⚠️ NOTES:\n" +
            "• RFID UIDs: unique, numeric\n" +
            "• Date: YYYY-MM-DD\n" +
            "• Role: student/teacher/admin\n" +
            "• Status: active/inactive\n" +
            "• Students need: Grade,\n" +
            "  Section, Class Type\n" +
            "• Class Type: morning/afternoon"
        );
        instructions.setRows(10);
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        
        instructionsPanel.add(new JScrollPane(instructions), BorderLayout.CENTER);
        topSection.add(instructionsPanel);
        
        // Drop Zone Panel (Right)
        JPanel dropZoneContainer = new JPanel(new BorderLayout());
        dropZoneContainer.setBorder(BorderFactory.createTitledBorder("File Selection"));
        
        dropZone = new JPanel(new BorderLayout());
        dropZone.setBackground(new Color(240, 248, 255));
        dropZone.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JPanel dropContent = new JPanel();
        dropContent.setLayout(new BoxLayout(dropContent, BoxLayout.Y_AXIS));
        dropContent.setOpaque(false);
        
        JLabel dropIcon = new JLabel("📁", SwingConstants.CENTER);
        dropIcon.setFont(new Font("Arial", Font.PLAIN, 48));
        dropIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel dropText1 = new JLabel("Drag & Drop CSV File Here");
        dropText1.setFont(new Font("Arial", Font.BOLD, 14));
        dropText1.setAlignmentX(Component.CENTER_ALIGNMENT);
        dropText1.setForeground(new Color(0, 102, 204));
        
        JLabel dropText2 = new JLabel("or");
        dropText2.setFont(new Font("Arial", Font.PLAIN, 12));
        dropText2.setAlignmentX(Component.CENTER_ALIGNMENT);
        dropText2.setForeground(Color.GRAY);
        
        JButton browseButton = new JButton("Browse Files");
        browseButton.setFont(new Font("Arial", Font.BOLD, 12));
        browseButton.setBackground(new Color(0, 102, 204));
        browseButton.setForeground(Color.WHITE);
        browseButton.setFocusPainted(false);
        browseButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        browseButton.addActionListener(e -> selectFile());
        
        fileLabel = new JLabel("No file selected");
        fileLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        fileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        fileLabel.setForeground(Color.DARK_GRAY);
        
        dropContent.add(dropIcon);
        dropContent.add(Box.createVerticalStrut(10));
        dropContent.add(dropText1);
        dropContent.add(Box.createVerticalStrut(8));
        dropContent.add(dropText2);
        dropContent.add(Box.createVerticalStrut(8));
        dropContent.add(browseButton);
        dropContent.add(Box.createVerticalStrut(15));
        dropContent.add(fileLabel);
        
        dropZone.add(dropContent, BorderLayout.CENTER);
        
        // Enable drag and drop
        setupDragAndDrop();
        
        dropZoneContainer.add(dropZone, BorderLayout.CENTER);
        topSection.add(dropZoneContainer);
        
        contentPanel.add(topSection, BorderLayout.NORTH);
        
        // Preview Table Panel
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder("Import Preview"));
        
        String[] columns = {"Row", "RFID UID", "Full Name", "Role", "Email", 
                           "Birthday", "Grade", "Section", "Class Type", "Validation"};
        previewTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        previewTable = new JTable(previewTableModel);
        previewTable.setFont(new Font("Arial", Font.PLAIN, 11));
        previewTable.setRowHeight(22);
        previewTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        previewTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        // Set column widths
        previewTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // Row
        previewTable.getColumnModel().getColumn(1).setPreferredWidth(100); // RFID
        previewTable.getColumnModel().getColumn(2).setPreferredWidth(200); // Name
        previewTable.getColumnModel().getColumn(3).setPreferredWidth(70);  // Role
        previewTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Email
        previewTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Birthday
        previewTable.getColumnModel().getColumn(6).setPreferredWidth(60);  // Grade
        previewTable.getColumnModel().getColumn(7).setPreferredWidth(80);  // Section
        previewTable.getColumnModel().getColumn(8).setPreferredWidth(90);  // Class Type
        previewTable.getColumnModel().getColumn(9).setPreferredWidth(250); // Validation
        
        previewPanel.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        contentPanel.add(previewPanel, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        importButton = new JButton("Import Users");
        importButton.setFont(new Font("Arial", Font.BOLD, 14));
        importButton.setBackground(new Color(0, 153, 51)); // Green
        importButton.setForeground(Color.WHITE);
        importButton.setFocusPainted(false);
        importButton.setEnabled(false);
        importButton.addActionListener(e -> importUsers());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 12));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(importButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupDragAndDrop() {
        new DropTarget(dropZone, new DropTargetListener() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                dropZone.setBackground(new Color(220, 240, 255));
                dropZone.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 153, 255), 3, true),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            
            @Override
            public void dragOver(DropTargetDragEvent dtde) {
                // Do nothing
            }
            
            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {
                // Do nothing
            }
            
            @Override
            public void dragExit(DropTargetEvent dte) {
                dropZone.setBackground(new Color(240, 248, 255));
                dropZone.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    Transferable transferable = dtde.getTransferable();
                    
                    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        @SuppressWarnings("unchecked")
                        List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                        
                        if (!files.isEmpty()) {
                            File file = files.get(0);
                            if (file.getName().toLowerCase().endsWith(".csv")) {
                                selectedFile = file;
                                fileLabel.setText("Selected: " + file.getName());
                                loadAndPreviewCSV();
                            } else {
                                JOptionPane.showMessageDialog(BulkImportDialog.this,
                                    "Please drop a CSV file (.csv)",
                                    "Invalid File Type",
                                    JOptionPane.WARNING_MESSAGE);
                            }
                        }
                    }
                    
                    dtde.dropComplete(true);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    dtde.dropComplete(false);
                }
                
                // Reset appearance
                dropZone.setBackground(new Color(240, 248, 255));
                dropZone.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
    }
    
    private void downloadTemplate() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV Template");
        fileChooser.setSelectedFile(new File("user_import_template.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                // Write CSV header
                writer.println("rfid_uid,full_name,role,status,parent_email,birthday,grade,section,class_type");
                
                // Write example rows
                writer.println("# Example rows (delete these and add your own data):");
                writer.println("123456789,\"DELA CRUZ, JUAN P.\",student,active,parent@email.com,2015-03-15,G1,MATTHEW,morning");
                writer.println("987654321,\"SANTOS, MARIA C.\",student,active,parent2@email.com,2015-05-20,G2,MARK,morning");
                writer.println("555123456,\"REYES, PEDRO L.\",teacher,active,teacher@email.com,1985-08-10,,,");
                writer.println();
                writer.println("# NOTES:");
                writer.println("# - RFID UID must be unique and numeric (no letters)");
                writer.println("# - Role: student, teacher, or admin");
                writer.println("# - Status: active or inactive");
                writer.println("# - Birthday format: YYYY-MM-DD (e.g., 2021-01-28)");
                writer.println("# - For students: grade, section, and class_type are REQUIRED");
                writer.println("# - Class Type: morning or afternoon");
                writer.println("# - Use quotes around names with commas: \"DELA CRUZ, JUAN\"");
                writer.println("# - Delete all comment lines (starting with #) before importing");
                
                JOptionPane.showMessageDialog(this, 
                    "CSV template saved successfully!\n\n" +
                    "Location: " + file.getAbsolutePath() + "\n\n" +
                    "Open it with Excel or any spreadsheet software to fill in your data.",
                    "Template Downloaded", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error creating template: " + e.getMessage(),
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }
            
            @Override
            public String getDescription() {
                return "CSV Files (*.csv)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            fileLabel.setText("Selected: " + selectedFile.getName());
            loadAndPreviewCSV();
        }
    }
    
    private void loadAndPreviewCSV() {
        previewTableModel.setRowCount(0);
        importData.clear();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            String line;
            int rowNumber = 0;
            boolean headerSkipped = false;
            
            while ((line = reader.readLine()) != null) {
                // Skip comments and empty lines
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }
                
                // Skip header
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                
                rowNumber++;
                
                // Parse CSV line (handle commas in quoted fields)
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                
                if (parts.length < 9) {
                    JOptionPane.showMessageDialog(this, 
                        "Invalid CSV format at row " + rowNumber + ". Expected 9 columns.\n" +
                        "Found " + parts.length + " columns.",
                        "Format Error", 
                        JOptionPane.ERROR_MESSAGE);
                    continue;
                }
                
                // Clean up values
                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim().replace("\"", "");
                }
                
                UserImportRow importRow = new UserImportRow();
                importRow.rowNumber = rowNumber;
                importRow.rfidUid = parts[0];
                importRow.fullName = parts[1];
                importRow.role = parts[2].toLowerCase();
                importRow.status = parts[3].toLowerCase();
                importRow.parentEmail = parts[4].isEmpty() ? null : parts[4];
                importRow.birthday = parts[5].isEmpty() ? null : parts[5];
                importRow.grade = parts[6].isEmpty() ? null : parts[6];
                importRow.section = parts[7].isEmpty() ? null : parts[7];
                importRow.classType = parts[8].isEmpty() ? null : parts[8].toLowerCase();
                
                // Validate
                String validationError = validateRow(importRow);
                importRow.validationStatus = validationError == null ? "✓ Valid" : "✗ " + validationError;
                
                importData.add(importRow);
                
                // Add to preview table
                Object[] rowData = {
                    rowNumber,
                    importRow.rfidUid.isEmpty() ? "(blank)" : importRow.rfidUid,
                    importRow.fullName,
                    importRow.role,
                    importRow.parentEmail == null ? "-" : importRow.parentEmail,
                    importRow.birthday == null ? "-" : importRow.birthday,
                    importRow.grade == null ? "-" : importRow.grade,
                    importRow.section == null ? "-" : importRow.section,
                    importRow.classType == null ? "-" : importRow.classType,
                    importRow.validationStatus
                };
                previewTableModel.addRow(rowData);
            }
            
            if (importData.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No valid data found in CSV file!",
                    "Empty File", 
                    JOptionPane.WARNING_MESSAGE);
                importButton.setEnabled(false);
            } else {
                importButton.setEnabled(true);
                
                long validCount = importData.stream()
                    .filter(row -> row.validationStatus.startsWith("✓"))
                    .count();
                long errorCount = importData.size() - validCount;
                
                JOptionPane.showMessageDialog(this, 
                    "CSV loaded successfully!\n\n" +
                    "Total rows: " + importData.size() + "\n" +
                    "✓ Valid: " + validCount + "\n" +
                    "✗ Errors: " + errorCount + "\n\n" +
                    "Review the preview below and click 'Import Users' to proceed.",
                    "File Loaded", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error reading CSV file: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String validateRow(UserImportRow row) {
        // Validate RFID UID
        if (row.rfidUid == null || row.rfidUid.trim().isEmpty()) {
            return "RFID UID is required";
        }
        
        try {
            Long.parseLong(row.rfidUid);
        } catch (NumberFormatException e) {
            return "RFID UID must be numeric";
        }
        
        // Validate full name
        if (row.fullName == null || row.fullName.trim().isEmpty()) {
            return "Full name is required";
        }
        
        // Validate role
        if (!Arrays.asList("student", "teacher", "admin").contains(row.role)) {
            return "Invalid role (must be: student, teacher, or admin)";
        }
        
        // Validate status
        if (!Arrays.asList("active", "inactive").contains(row.status)) {
            return "Invalid status (must be: active or inactive)";
        }
        
        // Validate email format if provided
        if (row.parentEmail != null && !row.parentEmail.isEmpty()) {
            if (!row.parentEmail.matches(Constants.Validation.EMAIL_PATTERN)) {
                return "Invalid email format";
            }
        }
        
        // Validate birthday format if provided
        if (row.birthday != null && !row.birthday.isEmpty()) {
            try {
                LocalDate.parse(row.birthday);
            } catch (Exception e) {
                return "Invalid birthday format (use YYYY-MM-DD)";
            }
        }
        
        // Validate student-specific fields
        if ("student".equals(row.role)) {
            if (row.grade == null || row.grade.trim().isEmpty()) {
                return "Grade is required for students";
            }
            if (row.section == null || row.section.trim().isEmpty()) {
                return "Section is required for students";
            }
            if (row.classType == null || row.classType.trim().isEmpty()) {
                return "Class type is required for students";
            }
            if (!Arrays.asList("morning", "afternoon").contains(row.classType)) {
                return "Invalid class type (must be: morning or afternoon)";
            }
        }
        
        return null; // Valid
    }
    
    private void importUsers() {
        // Check if there are any validation errors
        long errorCount = importData.stream()
            .filter(row -> !row.validationStatus.startsWith("✓"))
            .count();
        
        if (errorCount > 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ Warning: " + errorCount + " row(s) have validation errors.\n\n" +
                "Do you want to import only the valid rows?",
                "Validation Errors Found",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        int successCount = 0;
        int failCount = 0;
        StringBuilder errors = new StringBuilder();
        
        for (UserImportRow row : importData) {
            // Skip invalid rows
            if (!row.validationStatus.startsWith("✓")) {
                failCount++;
                continue;
            }
            
            try {
                // Create User object
                User user = new User();
                user.setRfidUid(row.rfidUid);
                user.setFullName(row.fullName);
                user.setRole(row.role);
                user.setStatus(row.status);
                user.setParentEmail(row.parentEmail);
                
                if (row.birthday != null && !row.birthday.isEmpty()) {
                    LocalDate date = LocalDate.parse(row.birthday);
                    user.setBirthday(Date.valueOf(date));
                }
                
                // Create Student object if applicable
                Student student = null;
                if ("student".equals(row.role)) {
                    student = new Student();
                    student.setGrade(row.grade);
                    student.setSection(row.section);
                    student.setClassType(row.classType);
                }
                
                // Save to database
                userService.addUser(user, student);
                successCount++;
                
            } catch (Exception e) {
                failCount++;
                errors.append("Row ").append(row.rowNumber)
                      .append(" (").append(row.fullName).append("): ")
                      .append(e.getMessage()).append("\n");
            }
        }
        
        // Show results
        StringBuilder message = new StringBuilder();
        message.append("Import completed!\n\n");
        message.append("✓ Successfully imported: ").append(successCount).append(" user(s)\n");
        message.append("✗ Failed: ").append(failCount).append(" user(s)");
        
        if (errors.length() > 0) {
            message.append("\n\n━━━━━━━━━━━━━━━━━━━━━━━━\nErrors:\n").append(errors.toString());
        }
        
        JOptionPane.showMessageDialog(this, message.toString(), "Import Results", 
            failCount == 0 ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        
        // Refresh parent panel
        if (successCount > 0) {
            parentPanel.loadUsers();
        }
        
        // Close dialog if all successful
        if (failCount == 0) {
            dispose();
        }
    }
    
    /**
     * Helper class to hold import row data
     */
    private static class UserImportRow {
        int rowNumber;
        String rfidUid;
        String fullName;
        String role;
        String status;
        String parentEmail;
        String birthday;
        String grade;
        String section;
        String classType;
        String validationStatus;
    }
}