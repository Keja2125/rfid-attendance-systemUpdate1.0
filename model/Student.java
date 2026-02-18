package model;

/**
 * Represents a student with additional academic information.
 * Extends the base user information with student-specific fields.
 */
public class Student {
    
    private int userId;
    private String grade;
    private String section;
    private String classType;
    
    /**
     * Default constructor.
     */
    public Student() {
    }
    
    /**
     * Full constructor with all fields.
     */
    public Student(int userId, String grade, String section, String classType) {
        this.userId = userId;
        this.grade = grade;
        this.section = section;
        this.classType = classType;
    }
    
    // Getters and Setters
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public String getSection() {
        return section;
    }
    
    public void setSection(String section) {
        this.section = section;
    }
    
    public String getClassType() {
        return classType;
    }
    
    public void setClassType(String classType) {
        this.classType = classType;
    }
    
    /**
     * Gets formatted grade and section.
     * @return Formatted string (e.g., "Grade 11 - ICT 201")
     */
    public String getGradeSection() {
        if (grade != null && section != null) {
            return "Grade " + grade + " - " + section;
        }
        return "-";
    }
    
    /**
     * Checks if the student is in morning class.
     * @return true if morning class, false otherwise
     */
    public boolean isMorningClass() {
        return "morning".equalsIgnoreCase(classType);
    }
    
    /**
     * Checks if the student is in afternoon class.
     * @return true if afternoon class, false otherwise
     */
    public boolean isAfternoonClass() {
        return "afternoon".equalsIgnoreCase(classType);
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "userId=" + userId +
                ", grade='" + grade + '\'' +
                ", section='" + section + '\'' +
                ", classType='" + classType + '\'' +
                '}';
    }
}
