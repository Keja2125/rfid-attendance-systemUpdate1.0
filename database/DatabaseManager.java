package database;

import util.ConfigManager;
import java.sql.*;

/**
 * Database connection and utility manager.
 * Provides centralized database access and helper methods.
 */
public class DatabaseManager {
    
    private static final ConfigManager config = ConfigManager.getInstance();
    private static final String DB_URL = config.getDatabaseUrl();
    private static final String DB_USER = config.getDatabaseUser();
    private static final String DB_PASSWORD = config.getDatabasePassword();
    
    /**
     * Gets a database connection.
     * @return Active database connection
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false", 
            DB_USER, 
            DB_PASSWORD
        );
    }
    
    /**
     * Checks if a column exists in a table.
     * @param conn Database connection
     * @param tableName Table name
     * @param columnName Column name
     * @return true if column exists, false otherwise
     */
    public static boolean columnExists(Connection conn, String tableName, String columnName) {
        try {
            DatabaseMetaData metadata = conn.getMetaData();
            ResultSet rs = metadata.getColumns(null, null, tableName, columnName);
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Adds a column to a table if it doesn't exist.
     * @param conn Database connection
     * @param tableName Table name
     * @param columnName Column name
     * @param columnDefinition Column definition (type and constraints)
     */
    public static void addColumnIfNotExists(Connection conn, String tableName, 
                                           String columnName, String columnDefinition) {
        try {
            if (!columnExists(conn, tableName, columnName)) {
                String sql = "ALTER TABLE " + tableName + " ADD COLUMN " + 
                           columnName + " " + columnDefinition;
                Statement stmt = conn.createStatement();
                stmt.executeUpdate(sql);
                stmt.close();
                System.out.println("✓ Added " + columnName + " column to " + tableName + " table");
            }
        } catch (SQLException e) {
            System.out.println("Note: Error adding " + columnName + " to " + tableName + ": " + e.getMessage());
        }
    }
    
    /**
     * Masks a UID for display purposes.
     * @param uid The UID to mask
     * @return Masked UID (e.g., "****1234")
     */
    public static String maskUid(String uid) {
        if (uid == null || uid.length() <= 4) return uid;
        return "****" + uid.substring(uid.length() - 4);
    }
    
    /**
     * Closes database resources safely.
     * @param rs ResultSet to close
     * @param stmt Statement to close
     * @param conn Connection to close
     */
    public static void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing database resources: " + e.getMessage());
        }
    }
}
