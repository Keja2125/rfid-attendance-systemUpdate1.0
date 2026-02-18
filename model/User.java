package model;

import java.sql.Date;

/**
 * Represents a system user (student, teacher, or admin).
 * Contains all user-related information including personal details and credentials.
 */
public class User {
    
    private int userId;
    private String rfidUid;
    private String fullName;
    private String role;
    private String status;
    private String photoPath;
    private String parentEmail;
    private Date birthday;
    
    /**
     * Default constructor.
     */
    public User() {
    }
    
    /**
     * Full constructor with all fields.
     */
    public User(int userId, String rfidUid, String fullName, String role, 
                String status, String photoPath, String parentEmail, Date birthday) {
        this.userId = userId;
        this.rfidUid = rfidUid;
        this.fullName = fullName;
        this.role = role;
        this.status = status;
        this.photoPath = photoPath;
        this.parentEmail = parentEmail;
        this.birthday = birthday;
    }
    
    // Getters and Setters
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getRfidUid() {
        return rfidUid;
    }
    
    public void setRfidUid(String rfidUid) {
        this.rfidUid = rfidUid;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPhotoPath() {
        return photoPath;
    }
    
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
    
    public String getParentEmail() {
        return parentEmail;
    }
    
    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }
    
    public Date getBirthday() {
        return birthday;
    }
    
    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }
    
    /**
     * Generates a user code based on role and ID.
     * @return User code (e.g., "STU-00001" or "TCH-00001")
     */
    public String getUserCode() {
        if ("student".equals(role)) {
            return "STU-" + String.format("%05d", userId);
        } else if ("teacher".equals(role)) {
            return "TCH-" + String.format("%05d", userId);
        }
        return "USR-" + String.format("%05d", userId);
    }
    
    /**
     * Checks if the user is active.
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return "active".equals(status);
    }
    
    /**
     * Checks if the user is a student.
     * @return true if student, false otherwise
     */
    public boolean isStudent() {
        return "student".equals(role);
    }
    
    /**
     * Checks if the user is a teacher.
     * @return true if teacher, false otherwise
     */
    public boolean isTeacher() {
        return "teacher".equals(role);
    }
    
    /**
     * Checks if the user is an admin.
     * @return true if admin, false otherwise
     */
    public boolean isAdmin() {
        return "admin".equals(role);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", rfidUid='" + rfidUid + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
