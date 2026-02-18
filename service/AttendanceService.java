package service;

import model.*;
import database.DatabaseManager;
import util.Constants;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Service class for handling attendance processing logic.
 * Manages attendance recording, late/early detection, and status determination.
 */
public class AttendanceService {
    
    /**
     * Processes attendance for a user by RFID scan.
     * Determines whether to record TIME IN or TIME OUT and calculates status.
     * 
     * @param rfidUid The RFID card UID
     * @return AttendanceRecord with updated information
     * @throws SQLException if database error occurs
     * @throws IllegalArgumentException if card not registered or inactive
     */
    public AttendanceRecord processAttendance(String rfidUid) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        
        try {
            // Get user info
            User user = getUserByRfid(conn, rfidUid);
            if (user == null || !user.isActive()) {
                throw new IllegalArgumentException(Constants.Messages.CARD_NOT_REGISTERED);
            }
            
            // Get student info if applicable
            Student student = null;
            if (user.isStudent()) {
                student = getStudentInfo(conn, user.getUserId());
            }
            
            // Get current date and time
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            
            // Check existing attendance
            AttendanceRecord record = getAttendanceRecord(conn, user.getUserId(), currentDate);
            
            if (record == null) {
                // Record TIME IN
                record = recordTimeIn(conn, user, student, currentDate, currentTime);
            } else if (!record.hasTimeOut()) {
                // Record TIME OUT
                recordTimeOut(conn, record, user, student, currentTime);
            } else {
                throw new IllegalArgumentException(Constants.Messages.ALREADY_COMPLETED);
            }
            
            return record;
            
        } finally {
            conn.close();
        }
    }
    
    /**
     * Gets user by RFID UID.
     */
    private User getUserByRfid(Connection conn, String rfidUid) throws SQLException {
        String sql = "SELECT u.*, s.grade, s.section FROM users u " +
                    "LEFT JOIN students s ON u.user_id = s.user_id " +
                    "WHERE u.rfid_uid = ?";
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, rfidUid);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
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
        
        return null;
    }
    
    /**
     * Gets student information.
     */
    private Student getStudentInfo(Connection conn, int userId) throws SQLException {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            Student student = new Student();
            student.setUserId(userId);
            student.setGrade(rs.getString("grade"));
            student.setSection(rs.getString("section"));
            
            // Try to get class_type if column exists
            if (DatabaseManager.columnExists(conn, "students", "class_type")) {
                student.setClassType(rs.getString("class_type"));
            } else {
                student.setClassType(Constants.ClassType.MORNING);
            }
            
            return student;
        }
        
        return null;
    }
    
    /**
     * Gets existing attendance record for today.
     */
    private AttendanceRecord getAttendanceRecord(Connection conn, int userId, LocalDate date) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE user_id = ? AND date = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);
        stmt.setDate(2, Date.valueOf(date));
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            AttendanceRecord record = new AttendanceRecord();
            record.setId(rs.getInt("id"));
            record.setUserId(rs.getInt("user_id"));
            record.setDate(rs.getDate("date"));
            record.setTimeIn(rs.getTime("time_in"));
            record.setTimeOut(rs.getTime("time_out"));
            
            if (DatabaseManager.columnExists(conn, "attendance", "status")) {
                record.setStatus(rs.getString("status"));
                record.setLateMinutes(rs.getInt("late_minutes"));
                record.setEarlyOutMinutes(rs.getInt("early_out_minutes"));
            }
            
            return record;
        }
        
        return null;
    }
    
    /**
     * Records TIME IN.
     */
    private AttendanceRecord recordTimeIn(Connection conn, User user, Student student, 
                                         LocalDate date, LocalTime time) throws SQLException {
        // Calculate status and late minutes
        String status = Constants.Status.PRESENT;
        int lateMinutes = 0;
        
        if (user.isStudent() && student != null) {
            lateMinutes = calculateLateMinutes(time, student.getClassType());
            if (lateMinutes > 0) {
                status = Constants.Status.LATE;
            }
        }
        
        // Insert attendance record
        try {
            String sql = "INSERT INTO attendance (user_id, date, time_in, status, late_minutes) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, user.getUserId());
            stmt.setDate(2, Date.valueOf(date));
            stmt.setTime(3, Time.valueOf(time));
            stmt.setString(4, status);
            stmt.setInt(5, lateMinutes);
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            int recordId = 0;
            if (rs.next()) {
                recordId = rs.getInt(1);
            }
            
            // Create and return record
            AttendanceRecord record = new AttendanceRecord();
            record.setId(recordId);
            record.setUserId(user.getUserId());
            record.setDate(Date.valueOf(date));
            record.setTimeIn(Time.valueOf(time));
            record.setStatus(status);
            record.setLateMinutes(lateMinutes);
            
            return record;
            
        } catch (SQLException e) {
            // Fallback if status column doesn't exist
            if (e.getMessage().contains("status")) {
                String sql = "INSERT INTO attendance (user_id, date, time_in) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                stmt.setInt(1, user.getUserId());
                stmt.setDate(2, Date.valueOf(date));
                stmt.setTime(3, Time.valueOf(time));
                stmt.executeUpdate();
                
                AttendanceRecord record = new AttendanceRecord();
                record.setUserId(user.getUserId());
                record.setDate(Date.valueOf(date));
                record.setTimeIn(Time.valueOf(time));
                record.setStatus(status);
                return record;
            }
            throw e;
        }
    }
    
    /**
     * Records TIME OUT.
     */
    private void recordTimeOut(Connection conn, AttendanceRecord record, User user, 
                              Student student, LocalTime time) throws SQLException {
        // Calculate status and early out minutes
        String status = Constants.Status.COMPLETED;
        int earlyOutMinutes = 0;
        
        if (user.isStudent() && student != null) {
            earlyOutMinutes = calculateEarlyOutMinutes(time, student.getClassType());
            if (earlyOutMinutes > 0) {
                status = Constants.Status.EARLY_OUT;
            }
        }
        
        // Update attendance record
        try {
            String sql = "UPDATE attendance SET time_out = ?, status = ?, early_out_minutes = ? " +
                        "WHERE user_id = ? AND date = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setTime(1, Time.valueOf(time));
            stmt.setString(2, status);
            stmt.setInt(3, earlyOutMinutes);
            stmt.setInt(4, record.getUserId());
            stmt.setDate(5, record.getDate());
            stmt.executeUpdate();
            
            record.setTimeOut(Time.valueOf(time));
            record.setStatus(status);
            record.setEarlyOutMinutes(earlyOutMinutes);
            
        } catch (SQLException e) {
            // Fallback if status column doesn't exist
            if (e.getMessage().contains("status") || e.getMessage().contains("early_out_minutes")) {
                String sql = "UPDATE attendance SET time_out = ? WHERE user_id = ? AND date = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setTime(1, Time.valueOf(time));
                stmt.setInt(2, record.getUserId());
                stmt.setDate(3, record.getDate());
                stmt.executeUpdate();
                
                record.setTimeOut(Time.valueOf(time));
                record.setStatus(status);
            } else {
                throw e;
            }
        }
    }
    
    /**
     * Calculates late minutes based on class type.
     */
    public int calculateLateMinutes(LocalTime currentTime, String classType) {
        LocalTime cutoff;
        
        if (Constants.ClassType.MORNING.equalsIgnoreCase(classType)) {
            cutoff = LocalTime.of(Constants.TimeBoundaries.MORNING_CUTOFF_HOUR, 0);
        } else {
            cutoff = LocalTime.of(Constants.TimeBoundaries.AFTERNOON_CUTOFF_HOUR, 0);
        }
        
        if (currentTime.isAfter(cutoff)) {
            return (int) java.time.Duration.between(cutoff, currentTime).toMinutes();
        }
        
        return 0;
    }
    
    /**
     * Calculates early out minutes based on class type.
     */
    public int calculateEarlyOutMinutes(LocalTime currentTime, String classType) {
        LocalTime expectedEnd;
        
        if (Constants.ClassType.MORNING.equalsIgnoreCase(classType)) {
            expectedEnd = LocalTime.of(Constants.TimeBoundaries.MORNING_END_HOUR, 0);
        } else {
            expectedEnd = LocalTime.of(Constants.TimeBoundaries.AFTERNOON_END_HOUR, 0);
        }
        
        if (currentTime.isBefore(expectedEnd)) {
            return (int) java.time.Duration.between(currentTime, expectedEnd).toMinutes();
        }
        
        return 0;
    }
    
    /**
     * Gets total days present for a user.
     */
    public int getTotalDaysPresent(int userId) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        try {
            String sql = "SELECT COUNT(DISTINCT date) as total FROM attendance WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } finally {
            conn.close();
        }
    }
}
