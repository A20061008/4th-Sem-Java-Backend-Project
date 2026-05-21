// Organizes this class into the 'models' package hierarchy
package models;

// Imports standard LocalDate to handle modern date operations in Java
import java.time.LocalDate;
// Imports standard Period to compute intervals (e.g. difference in years) between dates
import java.time.Period;

/**
 * 📦 STUDENT DATA MODEL
 * Represents a row in the 'students' table.
 */
// Declares the public class Student to represent student entities
public class Student {
    
    // Private field for holding unique database primary key student ID
    private int id;
    
    // Private field for holding student's full name
    private String name;
    
    // Private field for student's email address (unique field)
    private String email;
    
    // Private field for student's contact phone number
    private String phone;
    
    // Private field for referencing foreign key mapping to course ID
    private int courseId;
    
    // Helper field (non-persistent in students table) to hold joined Course table name for easy JSP/HTML listing
    private String courseName;
    
    // Private field holding student Date of Birth (stored as YYYY-MM-DD string for simple HTML inputs integration)
    private String dob;
    
    // Private field holding student registration timestamp
    private String createdAt;

    // Default Constructor: Required by Java Beans specifications for dynamic frame loading and bean instances
    public Student() {
        // Empty constructor body
    }

    // Parametric Constructor: Helps instantly construct complete student records during database queries
    public Student(int id, String name, String email, String phone, int courseId, String dob, String createdAt) {
        // Binds student record unique database ID
        this.id = id;
        // Binds student full name
        this.name = name;
        // Binds unique email address
        this.email = email;
        // Binds contact phone number
        this.phone = phone;
        // Binds foreign key course ID mapper
        this.courseId = courseId;
        // Binds Date of Birth string
        this.dob = dob;
        // Binds record generation timestamp
        this.createdAt = createdAt;
    }

    /**
     * 🧠 CALCULATE AGE HELPER METHOD
     * Dynamically calculates the student's age based on their Date of Birth (DOB).
     * 
     * @return Age in years
     */
    // Declares the public utility method getAge to calculate student age at runtime
    public int getAge() {
        // Guards against empty or uninitialized Date of Birth strings
        if (dob == null || dob.isEmpty()) {
            // Returns 0 default age if DOB is empty or null
            return 0;
        } // Ends if block
        
        // Starts a try block to handle potential date parsing format errors
        try {
            // Parses the DOB string (assumes YYYY-MM-DD format) into a modern LocalDate object
            LocalDate birthDate = LocalDate.parse(dob);
            
            // Resolves the current system calendar local date
            LocalDate currentDate = LocalDate.now();
            
            // Computes the difference in years between birthdate and today's date and returns it
            return Period.between(birthDate, currentDate).getYears();
            
        // Handles anomalies (like invalid date structures) safely
        } catch (Exception e) {
            // Returns 0 age boundary if date calculations crash
            return 0;
        } // Ends try-catch block
    } // Ends getAge method

    // Getter for unique Student ID
    public int getId() {
        // Returns the class variable id
        return id;
    }

    // Setter for unique Student ID
    public void setId(int id) {
        // Sets class field id to parameter argument id
        this.id = id;
    }

    // Getter for student name
    public String getName() {
        // Returns the class variable name
        return name;
    }

    // Setter for student name
    public void setName(String name) {
        // Sets class field name to parameter argument name
        this.name = name;
    }

    // Getter for unique student email
    public String getEmail() {
        // Returns the class variable email
        return email;
    }

    // Setter for unique student email
    public void setEmail(String email) {
        // Sets class field email to parameter argument email
        this.email = email;
    }

    // Getter for student contact phone
    public String getPhone() {
        // Returns the class variable phone
        return phone;
    }

    // Setter for student contact phone
    public void setPhone(String phone) {
        // Sets class field phone to parameter argument phone
        this.phone = phone;
    }

    // Getter for mapped foreign key course ID
    public int getCourseId() {
        // Returns the class variable courseId
        return courseId;
    }

    // Setter for mapped foreign key course ID
    public void setCourseId(int courseId) {
        // Sets class field courseId to parameter argument courseId
        this.courseId = courseId;
    }

    // Getter for helper field course name
    public String getCourseName() {
        // Returns the class variable courseName
        return courseName;
    }

    // Setter for helper field course name
    public void setCourseName(String courseName) {
        // Sets class field courseName to parameter argument courseName
        this.courseName = courseName;
    }

    // Getter for Date of Birth YYYY-MM-DD string
    public String getDob() {
        // Returns the class variable dob
        return dob;
    }

    // Setter for Date of Birth YYYY-MM-DD string
    public void setDob(String dob) {
        // Sets class field dob to parameter argument dob
        this.dob = dob;
    }

    // Getter for record generation timestamp
    public String getCreatedAt() {
        // Returns the class variable createdAt
        return createdAt;
    }

    // Setter for record generation timestamp
    public void setCreatedAt(String createdAt) {
        // Sets class field createdAt to parameter argument createdAt
        this.createdAt = createdAt;
    }
} // Ends the Student class declaration
