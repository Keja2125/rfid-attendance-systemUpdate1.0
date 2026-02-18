package service;

import model.*;
import util.*;
import javax.mail.*;
import javax.mail.internet.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Properties;

/**
 * Service class for handling email notifications.
 * Sends attendance notifications to parents and teachers.
 */
public class EmailService {
    
    private static EmailService instance;
    private final ConfigManager config;
    
    private EmailService() {
        config = ConfigManager.getInstance();
    }
    
    /**
     * Gets the singleton instance.
     */
    public static synchronized EmailService getInstance() {
        if (instance == null) {
            instance = new EmailService();
        }
        return instance;
    }
    
    /**
     * Sends attendance notification email.
     */
    public void sendAttendanceNotification(User user, Student student, AttendanceRecord record, String action) {
        String parentEmail = user.getParentEmail();
        
        if (parentEmail == null || parentEmail.trim().isEmpty()) {
            logEmail(user.getFullName(), user.getRole(), action, "Skipped - No email address");
            return;
        }
        
        if (!isValidEmail(parentEmail)) {
            logEmail(user.getFullName(), user.getRole(), action, "Failed - Invalid email format");
            return;
        }
        
        // Send email in background thread
        new Thread(() -> {
            try {
                sendEmail(user, student, record, action, parentEmail);
                logEmail(user.getFullName(), user.getRole(), action, "Success - Sent to " + parentEmail);
            } catch (Exception e) {
                logEmail(user.getFullName(), user.getRole(), action, "Failed - " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
    
    /**
     * Sends the actual email.
     */
    private void sendEmail(User user, Student student, AttendanceRecord record, 
                          String action, String email) throws MessagingException {
        // Email configuration
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", config.getSmtpHost());
        props.put("mail.smtp.port", config.getSmtpPort());
        
        // Create session
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    config.getEmailFrom(), 
                    config.getEmailPassword()
                );
            }
        });
        
        // Create message
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(config.getEmailFrom()));
        
        // Support multiple emails separated by commas
        String[] recipients = email.split(",");
        InternetAddress[] addresses = new InternetAddress[recipients.length];
        for (int i = 0; i < recipients.length; i++) {
            addresses[i] = new InternetAddress(recipients[i].trim());
        }
        message.setRecipients(Message.RecipientType.TO, addresses);
        
        // Set subject
        String subject;
        if (user.isStudent()) {
            subject = "SNLC Attendance: " + user.getFullName() + " - " + action + 
                     " (" + record.getDate() + ")";
        } else {
            subject = "SNLC Staff Attendance: " + user.getFullName() + " - " + action + 
                     " (" + record.getDate() + ")";
        }
        message.setSubject(subject);
        
        // Create HTML content
        String htmlContent = createEmailContent(user, student, record, action);
        message.setContent(htmlContent, "text/html; charset=utf-8");
        
        // Send email
        Transport.send(message);
    }
    
    /**
     * Creates HTML email content.
     */
    private String createEmailContent(User user, Student student, AttendanceRecord record, String action) {
        LocalTime time = "TIME IN".equals(action) ? 
                        record.getTimeIn().toLocalTime() : 
                        record.getTimeOut().toLocalTime();
        
        String formattedTime = TimeFormatter.to12HourFormat(time);
        String formattedDate = TimeFormatter.formatDateFull(record.getDate().toLocalDate());
        
        // Status color coding
        String statusColor;
        String statusIcon;
        
        switch (record.getStatus()) {
            case "Late":
                statusColor = "#FFA500";
                statusIcon = "⚠️";
                break;
            case "Present":
                statusColor = "#4CAF50";
                statusIcon = "✅";
                break;
            case "Completed":
                statusColor = "#2196F3";
                statusIcon = "✅";
                break;
            case "Early Out":
                statusColor = "#FF5722";
                statusIcon = "⚠️";
                break;
            default:
                statusColor = "#607D8B";
                statusIcon = "📝";
        }
        
        // Custom message
        String customMessage;
        if (user.isStudent()) {
            if ("TIME IN".equals(action)) {
                customMessage = Constants.Messages.EMAIL_STUDENT_TIME_IN;
            } else {
                customMessage = Constants.Messages.EMAIL_STUDENT_TIME_OUT;
            }
        } else {
            customMessage = Constants.Messages.EMAIL_TEACHER;
        }
        
        // Build HTML
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html lang='en'>");
        html.append("<head><meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 10px; }");
        html.append(".header { background-color: #800000; color: #FFD700; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; }");
        html.append(".content { padding: 20px; background-color: #f9f9f9; }");
        html.append(".status-box { padding: 15px; margin: 15px 0; border-left: 5px solid ").append(statusColor).append("; background-color: white; }");
        html.append(".details { margin: 15px 0; }");
        html.append(".detail-row { margin: 10px 0; }");
        html.append(".label { font-weight: bold; color: #800000; display: inline-block; width: 150px; }");
        html.append(".message-box { background-color: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; margin: 20px 0; border-radius: 5px; }");
        html.append(".footer { text-align: center; margin-top: 20px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 12px; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1 style='margin: 0;'>ST. NAZARETH LEARNING CENTER</h1>");
        html.append("<p style='margin: 5px 0 0 0;'>Attendance Notification System</p>");
        html.append("</div>");
        
        // Content
        html.append("<div class='content'>");
        
        // Status box
        html.append("<div class='status-box'>");
        html.append("<h2 style='color: ").append(statusColor).append("; margin-top: 0;'>");
        html.append(statusIcon).append(" ").append(action).append(" - ").append(record.getStatus());
        html.append("</h2>");
        
        if (record.getLateMinutes() > 0) {
            html.append("<p><strong>⚠️ Late by:</strong> ").append(record.getLateMinutes()).append(" minutes</p>");
        }
        if (record.getEarlyOutMinutes() > 0) {
            html.append("<p><strong>⚠️ Early out by:</strong> ").append(record.getEarlyOutMinutes()).append(" minutes</p>");
        }
        html.append("</div>");
        
        // Details
        html.append("<div class='details'>");
        html.append("<div class='detail-row'><span class='label'>Name:</span>").append(user.getFullName()).append("</div>");
        html.append("<div class='detail-row'><span class='label'>Role:</span>").append(user.getRole().toUpperCase()).append("</div>");
        
        if (user.isStudent() && student != null) {
            html.append("<div class='detail-row'><span class='label'>Grade/Section:</span>").append(student.getGradeSection()).append("</div>");
            html.append("<div class='detail-row'><span class='label'>Class Type:</span>").append(student.getClassType().toUpperCase()).append(" CLASS</div>");
        }
        
        html.append("<div class='detail-row'><span class='label'>Date:</span>").append(formattedDate).append("</div>");
        html.append("<div class='detail-row'><span class='label'>Time:</span>").append(formattedTime).append("</div>");
        html.append("<div class='detail-row'><span class='label'>Action:</span>").append(action).append("</div>");
        html.append("<div class='detail-row'><span class='label'>Status:</span><strong style='color: ").append(statusColor).append(";'>")
             .append(record.getStatus()).append("</strong></div>");
        html.append("</div>");
        
        // Custom message
        html.append("<div class='message-box'>");
        html.append("<p style='margin: 0; font-style: italic;'>").append(customMessage).append("</p>");
        html.append("</div>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p>This is an automated message from SNLC Attendance System.</p>");
        html.append("<p>Please do not reply to this email.</p>");
        html.append("<p>For inquiries, please contact the school administration.</p>");
        html.append("<p>© ").append(LocalDate.now().getYear()).append(" St. Nazareth Learning Center. All rights reserved.</p>");
        html.append("</div>");
        
        html.append("</div></div>");
        html.append("</body></html>");
        
        return html.toString();
    }
    
    /**
     * Validates email format.
     */
    private boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches(Constants.Validation.EMAIL_PATTERN);
    }
    
    /**
     * Logs email activity.
     */
    private void logEmail(String name, String role, String action, String status) {
        try (PrintWriter out = new PrintWriter(new FileWriter(Constants.EMAIL_LOG_FILE, true))) {
            String timestamp = TimeFormatter.formatForLog(LocalDateTime.now());
            String logEntry = timestamp + " | " + role.toUpperCase() + " | " + name + " | " + action + " | " + status;
            out.println(logEntry);
            System.out.println("📧 Email Log: " + logEntry);
        } catch (Exception e) {
            System.err.println("Error writing to email log: " + e.getMessage());
        }
    }
    
    /**
     * Checks if email is configured.
     */
    public boolean isConfigured() {
        return config.isEmailConfigured();
    }
}
