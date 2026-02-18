package util;

import java.awt.Color;

/**
 * System-wide constants for the RFID Attendance System.
 * Centralizes all configuration values, colors, and magic numbers.
 */
public class Constants {
    
    // Application Information
    public static final String APP_TITLE = "SNLC ATTENDANCE SYSTEM";
    public static final String APP_COPYRIGHT = "Thank you for trusting St. Nazareth Learning Center © SNLC Inc. All rights reserved.";
    
    // Admin Configuration
    public static final String DEFAULT_ADMIN_UID = "0009269290";
    public static final String DEFAULT_ADMIN_NAME = "Admin";
    
    // Directory Paths
    public static final String PHOTO_DIRECTORY = "photos/";
    public static final String EMAIL_LOG_FILE = "email_log.txt";
    
    // Color Scheme - Golden Yellow and Maroon
    public static final Color MAROON = new Color(128, 0, 0);
    public static final Color GOLDEN_YELLOW = new Color(255, 215, 0);
    public static final Color LIGHT_MAROON = new Color(165, 42, 42);
    public static final Color DARK_GOLD = new Color(184, 134, 11);
    
    // ✅ NEW: Table Row Highlighting Colors
    public static final Color LATE_BACKGROUND = new Color(255, 255, 200);      // Light Yellow
    public static final Color ABSENT_BACKGROUND = new Color(255, 200, 200);    // Light Red
    public static final Color EARLY_OUT_BACKGROUND = new Color(255, 230, 200); // Light Orange
    public static final Color NORMAL_BACKGROUND = Color.WHITE;
    
    // Time Boundaries
    public static final class TimeBoundaries {
        // Morning Class
        public static final int MORNING_START_HOUR = 6;
        public static final int MORNING_CUTOFF_HOUR = 8;
        public static final int MORNING_END_HOUR = 16;
        
        // Afternoon Class
        public static final int AFTERNOON_START_HOUR = 12;
        public static final int AFTERNOON_CUTOFF_HOUR = 14;
        public static final int AFTERNOON_END_HOUR = 20;
    }
    
    // UI Dimensions
    public static final class UIDimensions {
        public static final int MAIN_FRAME_WIDTH = 900;
        public static final int MAIN_FRAME_HEIGHT = 700;
        public static final int ADMIN_PANEL_WIDTH = 1400;
        public static final int ADMIN_PANEL_HEIGHT = 800;
        public static final int DIALOG_WIDTH = 900;
        public static final int DIALOG_HEIGHT = 700;
        public static final int PHOTO_SIZE = 140;
        public static final int PHOTO_DISPLAY_SIZE = 130;
    }
    
    // Database Configuration
    public static final class Database {
        public static final String DATABASE_NAME = "rfid_attendance";
        public static final String JDBC_PARAMS = "?allowPublicKeyRetrieval=true&useSSL=false";
    }
    
    // Status Values
    public static final class Status {
        public static final String ACTIVE = "active";
        public static final String INACTIVE = "inactive";
        public static final String PRESENT = "Present";
        public static final String LATE = "Late";
        public static final String ABSENT = "Absent";
        public static final String EARLY_OUT = "Early Out";
        public static final String COMPLETED = "Completed";
    }
    
    // Role Values
    public static final class Role {
        public static final String ADMIN = "admin";
        public static final String STUDENT = "student";
        public static final String TEACHER = "teacher";
    }
    
    // Class Types
    public static final class ClassType {
        public static final String MORNING = "morning";
        public static final String AFTERNOON = "afternoon";
    }
    
    // Messages
    public static final class Messages {
        public static final String SCAN_PROMPT = "Please scan your RFID card...";
        public static final String CARD_NOT_REGISTERED = "Card not registered or inactive!";
        public static final String TIME_IN_RECORDED = "✓ TIME IN RECORDED";
        public static final String TIME_OUT_RECORDED = "✓ TIME OUT RECORDED";
        public static final String ALREADY_COMPLETED = "Already completed attendance for today!";
        
        // Email Messages
        public static final String EMAIL_STUDENT_TIME_IN = "Thank you for trusting SNLC. Your child has safely entered SNLC.";
        public static final String EMAIL_STUDENT_TIME_OUT = "Thank you again for trusting SNLC. Your child has left SNLC.";
        public static final String EMAIL_TEACHER = "This is an automated attendance notification for staff monitoring.";
    }
    
    // Timer Intervals (milliseconds)
    public static final class Timers {
        public static final int CLOCK_UPDATE_INTERVAL = 1000;
        public static final int SUCCESS_MESSAGE_DURATION = 5000;
        public static final int ERROR_MESSAGE_DURATION = 3000;
        public static final int AUTO_REFRESH_INTERVAL = 30000;
    }
    
    // Date/Time Formats
    public static final class DateTimeFormats {
        public static final String CLOCK_FORMAT = "EEEE, MMMM dd, yyyy  •  hh:mm:ss a";
        public static final String TIME_12_HOUR = "hh:mm:ss a";
        public static final String DATE_FULL = "EEEE, MMMM dd, yyyy";
        public static final String DATE_SHORT = "yyyy-MM-dd";
        public static final String DATETIME_LOG = "yyyy-MM-dd HH:mm:ss";
    }
    
    // Email Configuration
    public static final class Email {
        public static final String SMTP_HOST_KEY = "email.smtp.host";
        public static final String SMTP_PORT_KEY = "email.smtp.port";
        public static final String DEFAULT_SMTP_HOST = "smtp.gmail.com";
        public static final String DEFAULT_SMTP_PORT = "587";
        public static final int EMAIL_SEND_DELAY_MS = 1000;
    }
    
    // Validation Patterns
    public static final class Validation {
        public static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    }
}