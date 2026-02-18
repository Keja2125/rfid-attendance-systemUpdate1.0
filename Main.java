import database.DatabaseInitializer;
import util.Constants;
import javax.swing.*;
import java.io.File;

/**
 * Main entry point for the RFID Attendance System.
 * Initializes the database and launches the UI.
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   RFID ATTENDANCE SYSTEM");
        System.out.println("   St. Nazareth Learning Center");
        System.out.println("========================================\n");
        
        // Create photos directory if it doesn't exist
        File photoDir = new File(Constants.PHOTO_DIRECTORY);
        if (!photoDir.exists()) {
            photoDir.mkdirs();
            System.out.println("✓ Created photos directory");
        }
        
        // Set Look and Feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("✓ UI theme loaded");
        } catch (Exception e) {
            System.err.println("✗ Could not set look and feel: " + e.getMessage());
        }
        
        // Initialize database
        System.out.println("\nInitializing database...");
        DatabaseInitializer.initialize();
        
        // Launch UI
        System.out.println("\nLaunching application...\n");
        SwingUtilities.invokeLater(() -> {
            ui.MainFrame frame = new ui.MainFrame();
            frame.setVisible(true);
        });
        
        System.out.println("========================================");
        System.out.println("Application started successfully!");
        System.out.println("========================================");
        System.out.println("\nScan your RFID card to begin.");
        System.out.println("Admin card UID: " + Constants.DEFAULT_ADMIN_UID);
    }
}
