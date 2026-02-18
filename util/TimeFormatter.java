package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for formatting dates and times throughout the application.
 * Provides consistent formatting for display purposes.
 */
public class TimeFormatter {
    
    /**
     * Converts a 24-hour time string to 12-hour format with AM/PM.
     * @param time24 Time in 24-hour format (HH:mm:ss)
     * @return Time in 12-hour format (hh:mm:ss a)
     */
    public static String to12HourFormat(String time24) {
        try {
            LocalTime lt = LocalTime.parse(time24);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.TIME_12_HOUR);
            return lt.format(formatter);
        } catch (Exception e) {
            return time24; // Return original if parsing fails
        }
    }
    
    /**
     * Converts a LocalTime to 12-hour format with AM/PM.
     * @param time The LocalTime object
     * @return Time in 12-hour format
     */
    public static String to12HourFormat(LocalTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.TIME_12_HOUR);
        return time.format(formatter);
    }
    
    /**
     * Formats a LocalDateTime for the clock display.
     * @param dateTime The LocalDateTime to format
     * @return Formatted date and time string
     */
    public static String formatClock(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.CLOCK_FORMAT);
        return dateTime.format(formatter);
    }
    
    /**
     * Formats a LocalDate to full format (e.g., "Monday, January 01, 2024").
     * @param date The date to format
     * @return Formatted date string
     */
    public static String formatDateFull(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.DATE_FULL);
        return date.format(formatter);
    }
    
    /**
     * Formats a LocalDate to short format (yyyy-MM-dd).
     * @param date The date to format
     * @return Formatted date string
     */
    public static String formatDateShort(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.DATE_SHORT);
        return date.format(formatter);
    }
    
    /**
     * Formats a LocalDateTime for logging purposes.
     * @param dateTime The datetime to format
     * @return Formatted datetime string for logs
     */
    public static String formatForLog(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DateTimeFormats.DATETIME_LOG);
        return dateTime.format(formatter);
    }
    
    /**
     * Calculates total hours between two times.
     * @param timeIn Start time
     * @param timeOut End time
     * @return Formatted duration string (H:MM)
     */
    public static String calculateTotalHours(LocalTime timeIn, LocalTime timeOut) {
        if (timeIn == null || timeOut == null) {
            return "-";
        }
        
        long hours = java.time.Duration.between(timeIn, timeOut).toHours();
        long minutes = java.time.Duration.between(timeIn, timeOut).toMinutes() % 60;
        return String.format("%d:%02d", hours, minutes);
    }
    
    /**
     * Checks if a given date is today.
     * @param date The date to check
     * @return true if the date is today, false otherwise
     */
    public static boolean isToday(LocalDate date) {
        return date.equals(LocalDate.now());
    }
    
    /**
     * Checks if today is the given birthday (month and day match).
     * @param birthday The birthday to check
     * @return true if today is the birthday, false otherwise
     */
    public static boolean isBirthday(LocalDate birthday) {
        if (birthday == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return today.getMonthValue() == birthday.getMonthValue() && 
               today.getDayOfMonth() == birthday.getDayOfMonth();
    }
}
