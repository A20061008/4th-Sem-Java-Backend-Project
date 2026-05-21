// Organizes this class under the 'dao' (Data Access Object) package
package dao;

// Imports our custom database connection utility manager class
import config.DbConnection;
// Imports the Course data model to map records into objects
import models.Course;
// Imports standard JDBC library objects for SQL execution and mapping
import java.sql.*;
// Imports standard ArrayList collection to accumulate database rows
import java.util.ArrayList;
// Imports standard List interface to declare collection return types
import java.util.List;

/**
 * 🛠️ COURSE DATA ACCESS OBJECT (DAO)
 * Handles all database operations relating to the 'courses' table.
 */
// Declares the public class CourseDao to isolate database operations
public class CourseDao {

    /**
     * 📖 GET ALL COURSES
     * Retrieves all courses from the master table for dynamic dropdown selection.
     */
    // Declares public method that queries courses and returns a List of Course objects, throwing SQLException
    public List<Course> getAllCourses() throws SQLException {
        // Initializes a new ArrayList container to store Course records
        List<Course> list = new ArrayList<>();
        
        // Formulates SQL query string selecting all fields and ordering them alphabetically
        String sql = "SELECT * FROM courses ORDER BY name ASC";
        
        // Opens a try-with-resources statement to auto-close connection, statement, and resultset
        try (Connection conn = DbConnection.getConnection(); // Retrieves active database connection
             PreparedStatement pstmt = conn.prepareStatement(sql); // Compiles the select SQL query
             ResultSet rs = pstmt.executeQuery()) { // Executes the query and returns a ResultSet database cursor
            
            // Iterates through the database rows as long as the cursor has a next entry
            while (rs.next()) {
                // Instantiates a Course model, retrieving fields by column labels and mapping them
                Course course = new Course(
                    rs.getInt("id"), // Maps courses table 'id' column
                    rs.getString("name"), // Maps courses table 'name' column
                    rs.getString("duration") // Maps courses table 'duration' column
                ); // Ends Course object binding
                
                // appends the mapped Course object into the accumulator list
                list.add(course);
            } // Ends while cursor loop
        } // Auto-closes connection, statement, and resultset
        
        // Returns the populated collection list to the caller
        return list;
    } // Ends getAllCourses method

    /**
     * 📊 GET TOTAL COURSE COUNT
     * Helper for dashboard analytics.
     */
    // Declares public method that counts courses in database and returns the integer, throwing SQLException
    public int getCourseCount() throws SQLException {
        // Formulates aggregate count query select statement
        String sql = "SELECT COUNT(*) FROM courses";
        
        // Starts a try-with-resources statement to auto-close connection, statement, and resultset
        try (Connection conn = DbConnection.getConnection(); // Obtains active connection
             PreparedStatement pstmt = conn.prepareStatement(sql); // Compiles the query
             ResultSet rs = pstmt.executeQuery()) { // Runs query and obtains database cursor
            
            // Verifies if the cursor returned any rows
            if (rs.next()) {
                // Retrieves the first column value representing count output and returns it
                return rs.getInt(1);
            } // Ends if block
        } // Auto-closes resource objects
        
        // Returns 0 if count failed or returned empty rows
        return 0;
    } // Ends getCourseCount method

    /**
     * 📊 GET STUDENT COUNT PER COURSE
     * Helper for pie chart distribution dashboard analytics.
     */
    public java.util.Map<String, Integer> getCourseDistribution() throws SQLException {
        java.util.Map<String, Integer> distribution = new java.util.LinkedHashMap<>();
        String sql = "SELECT c.name, COUNT(s.id) as student_count " +
                     "FROM courses c " +
                     "LEFT JOIN students s ON c.id = s.course_id " +
                     "GROUP BY c.id, c.name " +
                     "ORDER BY c.name ASC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                distribution.put(rs.getString("name"), rs.getInt("student_count"));
            }
        }
        return distribution;
    }
} // Ends CourseDao class declaration
