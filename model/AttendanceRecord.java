package model;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalTime;

/**
 * Represents an attendance record for a user on a specific date.
 * Contains time in/out information and attendance status.
 */
public class AttendanceRecord {
    
    private int id;
    private int userId;
    private Date date;
    private Time timeIn;
    private Time timeOut;
    private String status;
    private int lateMinutes;
    private int earlyOutMinutes;
    
    /**
     * Default constructor.
     */
    public AttendanceRecord() {
    }
    
    /**
     * Full constructor with all fields.
     */
    public AttendanceRecord(int id, int userId, Date date, Time timeIn, Time timeOut,
                           String status, int lateMinutes, int earlyOutMinutes) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
        this.lateMinutes = lateMinutes;
        this.earlyOutMinutes = earlyOutMinutes;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public Time getTimeIn() {
        return timeIn;
    }
    
    public void setTimeIn(Time timeIn) {
        this.timeIn = timeIn;
    }
    
    public Time getTimeOut() {
        return timeOut;
    }
    
    public void setTimeOut(Time timeOut) {
        this.timeOut = timeOut;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public int getLateMinutes() {
        return lateMinutes;
    }
    
    public void setLateMinutes(int lateMinutes) {
        this.lateMinutes = lateMinutes;
    }
    
    public int getEarlyOutMinutes() {
        return earlyOutMinutes;
    }
    
    public void setEarlyOutMinutes(int earlyOutMinutes) {
        this.earlyOutMinutes = earlyOutMinutes;
    }
    
    /**
     * Checks if time in has been recorded.
     * @return true if time in exists, false otherwise
     */
    public boolean hasTimeIn() {
        return timeIn != null;
    }
    
    /**
     * Checks if time out has been recorded.
     * @return true if time out exists, false otherwise
     */
    public boolean hasTimeOut() {
        return timeOut != null;
    }
    
    /**
     * Checks if attendance is complete (both time in and out recorded).
     * @return true if complete, false otherwise
     */
    public boolean isComplete() {
        return hasTimeIn() && hasTimeOut();
    }
    
    /**
     * Calculates total hours between time in and time out.
     * @return Formatted duration string (H:MM)
     */
    public String getTotalHours() {
        if (timeIn != null && timeOut != null) {
            LocalTime inTime = timeIn.toLocalTime();
            LocalTime outTime = timeOut.toLocalTime();
            long hours = java.time.Duration.between(inTime, outTime).toHours();
            long minutes = java.time.Duration.between(inTime, outTime).toMinutes() % 60;
            return String.format("%d:%02d", hours, minutes);
        }
        return "-";
    }
    
    /**
     * Gets formatted late minutes string.
     * @return Formatted late minutes or "-" if not late
     */
    public String getLateMinutesFormatted() {
        return lateMinutes > 0 ? lateMinutes + " mins" : "-";
    }
    
    /**
     * Gets formatted early out minutes string.
     * @return Formatted early out minutes or "-" if not early
     */
    public String getEarlyOutMinutesFormatted() {
        return earlyOutMinutes > 0 ? earlyOutMinutes + " mins" : "-";
    }
    
    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", date=" + date +
                ", timeIn=" + timeIn +
                ", timeOut=" + timeOut +
                ", status='" + status + '\'' +
                ", lateMinutes=" + lateMinutes +
                ", earlyOutMinutes=" + earlyOutMinutes +
                '}';
    }
}
