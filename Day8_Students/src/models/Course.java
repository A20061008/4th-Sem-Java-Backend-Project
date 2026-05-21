// Organizes this class into the 'models' package hierarchy
package models;

/**
 * 📦 COURSE DATA MODEL
 * Represents a row in the 'courses' master table.
 */
// Declares the public class Course to represent course entities
public class Course {
    
    // Declares private integer field to store unique database primary key ID
    private int id;
    
    // Declares private String field to hold the unique course name (e.g. Computer Science Engineering)
    private String name;
    
    // Declares private String field to hold the academic course duration (e.g. 4 Years)
    private String duration;

    // Default Constructor: Required by Java Beans specs for automated frameworks and instantiations
    public Course() {
        // Empty body constructor
    }

    // Parametric Constructor: Allows quick, single-line instantiation when reading rows from JDBC results
    public Course(int id, String name, String duration) {
        // Binds the parameter id to the class field id
        this.id = id;
        // Binds the parameter name to the class field name
        this.name = name;
        // Binds the parameter duration to the class field duration
        this.duration = duration;
    }

    // Getter for ID field: Safely returns private ID value
    public int getId() {
        // Returns the class variable id
        return id;
    }

    // Setter for ID field: Safely mutates the private ID value
    public void setId(int id) {
        // Sets the class variable id to the argument id
        this.id = id;
    }

    // Getter for Name field: Safely returns private course name
    public String getName() {
        // Returns the class variable name
        return name;
    }

    // Setter for Name field: Safely mutates the private course name
    public void setName(String name) {
        // Sets the class variable name to the argument name
        this.name = name;
    }

    // Getter for Duration field: Safely returns course duration
    public String getDuration() {
        // Returns the class variable duration
        return duration;
    }

    // Setter for Duration field: Safely mutates the course duration
    public void setDuration(String duration) {
        // Sets the class variable duration to the argument duration
        this.duration = duration;
    }
} // Ends the Course class declaration
