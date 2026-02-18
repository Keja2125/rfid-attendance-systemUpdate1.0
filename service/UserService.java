package service;

import model.User;
import model.Student;
import database.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for user management operations.
 * Handles CRUD operations for users and students.
 */
public class UserService {
    
    /**
     * Gets a user by their user ID.
     */
    public User getUserById(int userId) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            String sql = "SELECT * FROM users WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Gets a user by their RFID UID.
     */
    public User getUserByRfid(String rfidUid) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            String sql = "SELECT * FROM users WHERE rfid_uid = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, rfidUid);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Gets all users.
     */
    public List<User> getAllUsers() throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            List<User> users = new ArrayList<>();
            String sql = "SELECT * FROM users ORDER BY user_id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Searches users by name or RFID UID.
     */
    public List<User> searchUsers(String searchTerm) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            List<User> users = new ArrayList<>();
            String sql = "SELECT * FROM users WHERE LOWER(full_name) LIKE ? OR LOWER(rfid_uid) LIKE ? " +
                        "ORDER BY user_id DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchTerm.toLowerCase() + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Adds a new user.
     */
    public int addUser(User user, Student student) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            // Check if RFID already exists
            if (rfidExists(conn, user.getRfidUid())) {
                throw new SQLException("RFID UID already registered!");
            }
            
            // Insert user
            String userSql = "INSERT INTO users (rfid_uid, full_name, role, status, photo_path, parent_email, birthday) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, user.getRfidUid());
            userStmt.setString(2, user.getFullName());
            userStmt.setString(3, user.getRole());
            userStmt.setString(4, user.getStatus());
            userStmt.setString(5, user.getPhotoPath());
            userStmt.setString(6, user.getParentEmail());
            userStmt.setDate(7, user.getBirthday());
            userStmt.executeUpdate();
            
            // Get generated user ID
            ResultSet rs = userStmt.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) {
                userId = rs.getInt(1);
            }
            
            // Insert student info if applicable
            if (user.isStudent() && student != null && userId > 0) {
                insertStudentInfo(conn, userId, student);
            }
            
            return userId;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Updates an existing user.
     */
    public void updateUser(User user, Student student) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            // Update user
            String userSql = "UPDATE users SET full_name = ?, role = ?, status = ?, photo_path = ?, " +
                           "parent_email = ?, birthday = ? WHERE user_id = ?";
            PreparedStatement userStmt = conn.prepareStatement(userSql);
            userStmt.setString(1, user.getFullName());
            userStmt.setString(2, user.getRole());
            userStmt.setString(3, user.getStatus());
            userStmt.setString(4, user.getPhotoPath());
            userStmt.setString(5, user.getParentEmail());
            userStmt.setDate(6, user.getBirthday());
            userStmt.setInt(7, user.getUserId());
            userStmt.executeUpdate();
            
            // Update student info
            if (user.isStudent() && student != null) {
                updateStudentInfo(conn, user.getUserId(), student);
            } else {
                // Delete student record if role changed to non-student
                deleteStudentInfo(conn, user.getUserId());
            }
        } finally {
            conn.close();
        }
    }
    
    /**
     * Deletes a user.
     */
    public void deleteUser(int userId) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            String sql = "DELETE FROM users WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } finally {
            conn.close();
        }
    }
    
    /**
     * Gets student information for a user.
     */
    public Student getStudentInfo(int userId) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            String sql = "SELECT * FROM students WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Student student = new Student();
                student.setUserId(rs.getInt("user_id"));
                student.setGrade(rs.getString("grade"));
                student.setSection(rs.getString("section"));
                
                if (DatabaseManager.columnExists(conn, "students", "class_type")) {
                    student.setClassType(rs.getString("class_type"));
                }
                
                return student;
            }
            return null;
        } finally {
            conn.close();
        }
    }
    
    /**
     * Checks if RFID UID exists.
     */
    private boolean rfidExists(Connection conn, String rfidUid) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE rfid_uid = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, rfidUid);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
        return false;
    }
    
    /**
     * Inserts student information.
     */
    private void insertStudentInfo(Connection conn, int userId, Student student) throws SQLException {
        try {
            String sql = "INSERT INTO students (user_id, grade, section, class_type) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, student.getGrade());
            stmt.setString(3, student.getSection());
            stmt.setString(4, student.getClassType());
            stmt.executeUpdate();
        } catch (SQLException e) {
            // Fallback if class_type column doesn't exist
            if (e.getMessage().contains("class_type")) {
                String sql = "INSERT INTO students (user_id, grade, section) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, userId);
                stmt.setString(2, student.getGrade());
                stmt.setString(3, student.getSection());
                stmt.executeUpdate();
            } else {
                throw e;
            }
        }
    }
    
    /**
     * Updates student information.
     */
    private void updateStudentInfo(Connection conn, int userId, Student student) throws SQLException {
        // Check if student record exists
        String checkSql = "SELECT * FROM students WHERE user_id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, userId);
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next()) {
            // Update existing
            try {
                String sql = "UPDATE students SET grade = ?, section = ?, class_type = ? WHERE user_id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, student.getGrade());
                stmt.setString(2, student.getSection());
                stmt.setString(3, student.getClassType());
                stmt.setInt(4, userId);
                stmt.executeUpdate();
            } catch (SQLException e) {
                if (e.getMessage().contains("class_type")) {
                    String sql = "UPDATE students SET grade = ?, section = ? WHERE user_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, student.getGrade());
                    stmt.setString(2, student.getSection());
                    stmt.setInt(3, userId);
                    stmt.executeUpdate();
                } else {
                    throw e;
                }
            }
        } else {
            // Insert new
            insertStudentInfo(conn, userId, student);
        }
    }
    
    /**
     * Deletes student information.
     */
    private void deleteStudentInfo(Connection conn, int userId) throws SQLException {
        String sql = "DELETE FROM students WHERE user_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);
        stmt.executeUpdate();
    }
    
    /**
     * Maps ResultSet to User object.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setRfidUid(rs.getString("rfid_uid"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setPhotoPath(rs.getString("photo_path"));
        user.setParentEmail(rs.getString("parent_email"));
        user.setBirthday(rs.getDate("birthday"));
        return user;
    }
}
