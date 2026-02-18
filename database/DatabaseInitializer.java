package database;

import util.ConfigManager;
import util.Constants;
import java.sql.*;

/**
 * Initializes the database schema and default data.
 * Creates tables, adds missing columns, and registers default admin.
 */
public class DatabaseInitializer {
    
    private static final ConfigManager config = ConfigManager.getInstance();
    private static final String DB_USER = config.getDatabaseUser();
    private static final String DB_PASSWORD = config.getDatabasePassword();
    
    /**
     * Initializes the database schema.
     * Creates database, tables, and default admin user.
     */
    public static void initialize() {
        try {
            // Create database if it doesn't exist
            createDatabase();
            
            // Create tables
            createTables();
            
            // Add missing columns for backward compatibility
            addMissingColumns();
            
            // Register default admin
            registerDefaultAdmin();
            
            System.out.println("✓ Database initialized successfully!");
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("✗ Database initialization error: " + e.getMessage());
        }
    }
    
    /**
     * Creates the database if it doesn't exist.
     */
    private static void createDatabase() throws SQLException {
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/?allowPublicKeyRetrieval=true&useSSL=false", 
            DB_USER, 
            DB_PASSWORD
        );
        
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + Constants.Database.DATABASE_NAME);
        stmt.close();
        conn.close();
        
        System.out.println("✓ Database " + Constants.Database.DATABASE_NAME + " ready");
    }
    
    /**
     * Creates all required tables.
     */
    private static void createTables() throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        Statement stmt = conn.createStatement();
        
        // Create USERS table
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
            "user_id INT PRIMARY KEY AUTO_INCREMENT," +
            "rfid_uid VARCHAR(50) UNIQUE NOT NULL," +
            "full_name VARCHAR(100) NOT NULL," +
            "role VARCHAR(20) NOT NULL," +
            "status VARCHAR(10) DEFAULT 'active'," +
            "photo_path VARCHAR(255)," +
            "parent_email VARCHAR(100)," +
            "birthday DATE" +
            ")";
        stmt.executeUpdate(createUsersTable);
        System.out.println("✓ Users table ready");
        
        // Create STUDENTS table
        String createStudentsTable = "CREATE TABLE IF NOT EXISTS students (" +
            "user_id INT PRIMARY KEY," +
            "grade VARCHAR(20)," +
            "section VARCHAR(20)," +
            "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
            ")";
        stmt.executeUpdate(createStudentsTable);
        System.out.println("✓ Students table ready");
        
        // Create ATTENDANCE table
        String createAttendanceTable = "CREATE TABLE IF NOT EXISTS attendance (" +
            "id INT PRIMARY KEY AUTO_INCREMENT," +
            "user_id INT NOT NULL," +
            "date DATE NOT NULL," +
            "time_in TIME," +
            "time_out TIME," +
            "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE," +
            "UNIQUE KEY unique_attendance (user_id, date)" +
            ")";
        stmt.executeUpdate(createAttendanceTable);
        System.out.println("✓ Attendance table ready");
        
        stmt.close();
        conn.close();
    }
    
    /**
     * Adds missing columns to existing tables for backward compatibility.
     */
    private static void addMissingColumns() throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        
        // Add columns to students table
        DatabaseManager.addColumnIfNotExists(conn, "students", "class_type", 
            "VARCHAR(10) DEFAULT '" + Constants.ClassType.MORNING + "'");
        
        // Add columns to attendance table
        DatabaseManager.addColumnIfNotExists(conn, "attendance", "status", "VARCHAR(20)");
        DatabaseManager.addColumnIfNotExists(conn, "attendance", "late_minutes", "INT DEFAULT 0");
        DatabaseManager.addColumnIfNotExists(conn, "attendance", "early_out_minutes", "INT DEFAULT 0");
        
        conn.close();
    }
    
    /**
     * Registers the default admin user if not already registered.
     */
    private static void registerDefaultAdmin() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String checkSql = "SELECT * FROM users WHERE rfid_uid = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, Constants.DEFAULT_ADMIN_UID);
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                String insertSql = "INSERT INTO users (rfid_uid, full_name, role, status) VALUES (?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, Constants.DEFAULT_ADMIN_UID);
                insertStmt.setString(2, Constants.DEFAULT_ADMIN_NAME);
                insertStmt.setString(3, Constants.Role.ADMIN);
                insertStmt.setString(4, Constants.Status.ACTIVE);
                insertStmt.executeUpdate();
                System.out.println("✓ Default admin registered (UID: " + Constants.DEFAULT_ADMIN_UID + ")");
            } else {
                System.out.println("✓ Admin card already registered with UID: " + Constants.DEFAULT_ADMIN_UID);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("✗ Error registering default admin: " + e.getMessage());
        }
    }
}
