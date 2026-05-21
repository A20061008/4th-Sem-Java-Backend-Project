// Organizes this class under the 'dao' (Data Access Object) package namespace
package dao;

// Imports our custom database connection manager class to connect to XAMPP MySQL
import config.DbConnection;
// Imports the Student data model to bind query columns to Java objects
import models.Student;
// Imports standard JDBC library classes for prepared statements and queries
import java.sql.*;
// Imports standard ArrayList class to hold queried collections of students
import java.util.ArrayList;
// Imports standard List interface to establish collection return types
import java.util.List;

/**
 * 🛠️ STUDENT DATA ACCESS OBJECT (DAO)
 * Implements standard CRUD operations, email uniqueness checks, search filters, and pagination.
 */
// Declares the public class StudentDao containing core database transactions
public class StudentDao {

    /**
     * 👥 EMAIL UNIQUENESS CHECK
     * Returns true if the email is already registered to a student (excluding the current student during edits).
     */
    // Declares the method to verify if an email exists, passing current email and student ID to exclude
    public boolean isEmailExists(String email, int excludeId) throws SQLException {
        // Formulates SQL to count email occurrences excluding the current student record
        String sql = "SELECT COUNT(*) FROM students WHERE email = ? AND id != ?";
        
        // Opens a try-with-resources statement to manage JDBC resources and close them automatically
        try (Connection conn = DbConnection.getConnection(); // Obtains database connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles SQL statement
            
            // Binds the target email string to the first query parameter (?) placeholder
            pstmt.setString(1, email);
            
            // Binds the exclusion student ID to the second query parameter (?) placeholder
            pstmt.setInt(2, excludeId);
            
            // Executes query and opens database result cursor
            try (ResultSet rs = pstmt.executeQuery()) {
                
                // Moves cursor to first row
                if (rs.next()) {
                    
                    // Returns true if count is greater than 0, meaning email is already taken
                    return rs.getInt(1) > 0;
                } // Ends if block
            } // Auto-closes ResultSet cursor
        } // Auto-closes connection and prepared statement
        
        // Returns false if no matches were encountered
        return false;
    } // Ends isEmailExists method

    /**
     * 💾 CREATE: ADD A NEW STUDENT
     */
    // Declares method to save student object returning success boolean and throwing SQLException
    public boolean addStudent(Student s) throws SQLException {
        // Enforces email uniqueness by searching for the target email globally across all records
        if (isEmailExists(s.getEmail(), 0)) {
            
            // Halts transaction by throwing custom SQLException to block duplicates
            throw new SQLException("🚨 Duplicate Email Detected! A student with this email is already registered.");
        } // Ends validation check
        
        // Formulates parameterized SQL insert statement
        String sql = "INSERT INTO students (name, email, phone, course_id, dob) VALUES (?, ?, ?, ?, ?)";
        
        // Opens a try-with-resources statement to auto-manage JDBC connection and statement lifecycle
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles insert command
            
            // Binds name to the first SQL parameter position
            pstmt.setString(1, s.getName());
            
            // Binds email to the second SQL parameter position
            pstmt.setString(2, s.getEmail());
            
            // Binds phone number to the third SQL parameter position
            pstmt.setString(3, s.getPhone());
            
            // Binds course foreign key ID to the fourth SQL parameter position
            pstmt.setInt(4, s.getCourseId());
            
            // Converts DOB string into SQL Date object and binds it to the fifth parameter position
            pstmt.setDate(5, Date.valueOf(s.getDob()));
            
            // Executes database write and returns true if rows inserted exceeds 0
            return pstmt.executeUpdate() > 0;
        } // Auto-closes connection and statement
    } // Ends addStudent method

    /**
     * 📖 READ: GET SINGLE STUDENT BY ID (for pre-filling edit forms)
     */
    // Declares method retrieving student by primary key ID and throwing SQLException
    public Student getStudentById(int id) throws SQLException {
        // Formulates SQL joining students with courses to resolve student details and course details
        String sql = "SELECT s.*, c.name as course_name FROM students s " +
                     "INNER JOIN courses c ON s.course_id = c.id WHERE s.id = ?";
        
        // Opens a try-with-resources block to auto-close JDBC elements
        try (Connection conn = DbConnection.getConnection(); // Acquires database connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles query statement
            
            // Binds student primary key ID parameter
            pstmt.setInt(1, id);
            
            // Executes query and opens database result cursor
            try (ResultSet rs = pstmt.executeQuery()) {
                
                // Advances cursor to check if record exists
                if (rs.next()) {
                    
                    // Maps database columns to a new Student instance
                    Student s = new Student(
                        rs.getInt("id"), // Gets student primary key ID
                        rs.getString("name"), // Gets student name
                        rs.getString("email"), // Gets student email
                        rs.getString("phone"), // Gets student phone number
                        rs.getInt("course_id"), // Gets student course foreign key ID
                        rs.getDate("dob").toString(), // Gets DOB and converts to String format
                        rs.getTimestamp("created_at").toString() // Gets registration timestamp string
                    ); // Ends Student object mapping
                    
                    // Binds joined course name to the helper model property
                    s.setCourseName(rs.getString("course_name"));
                    
                    // Returns mapped student object
                    return s;
                } // Ends if block
            } // Auto-closes ResultSet cursor
        } // Auto-closes connection and prepared statement
        
        // Returns null if student ID does not match any database row
        return null;
    } // Ends getStudentById method

    /**
     * 📖 READ: GET STUDENTS WITH SEARCH & PAGINATION (ETL Core)
     */
    // Declares paginated list queries passing limit, offset, and search keywords
    public List<Student> getStudents(int limit, int offset, String search) throws SQLException {
        // Initializes accumulator list container for Student instances
        List<Student> list = new ArrayList<>();
        
        // Formulates baseline SQL select statement joining courses table
        String sql = "SELECT s.*, c.name as course_name FROM students s " +
                     "INNER JOIN courses c ON s.course_id = c.id ";
        
        // Evaluates if search keywords were submitted by user
        boolean hasSearch = (search != null && !search.trim().isEmpty());
        
        // Enforces search query filter if user entered query characters
        if (hasSearch) {
            
            // appends WHERE clause looking for matching names or course names
            sql += "WHERE s.name LIKE ? OR c.name LIKE ? ";
        } // Ends search conditional check
        
        // appends sorting logic and MySQL paginated limits and offsets
        sql += "ORDER BY s.created_at DESC LIMIT ? OFFSET ?";

        // Opens resources safely utilizing try-with-resources statement
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles paginated select query
            
            // Declares dynamic index tracker to handle variable parameter positions
            int paramIndex = 1;
            
            // Checks if search parameters need binding
            if (hasSearch) {
                
                // Formulates standard SQL wildcard search pattern (e.g. %query%)
                String likePattern = "%" + search.trim() + "%";
                
                // Binds wildcard string to first search parameter placeholder and increments index
                pstmt.setString(paramIndex++, likePattern);
                
                // Binds wildcard string to second search parameter placeholder and increments index
                pstmt.setString(paramIndex++, likePattern);
            } // Ends search binding check
            
            // Binds SQL return limit size constraint and increments index
            pstmt.setInt(paramIndex++, limit);
            
            // Binds SQL pagination row skip offset
            pstmt.setInt(paramIndex++, offset);

            // Runs query execution and initializes database cursor
            try (ResultSet rs = pstmt.executeQuery()) {
                
                // Iterates through retrieved records
                while (rs.next()) {
                    
                    // Maps database columns to student object
                    Student s = new Student(
                        rs.getInt("id"), // Binds ID
                        rs.getString("name"), // Binds name
                        rs.getString("email"), // Binds email
                        rs.getString("phone"), // Binds phone
                        rs.getInt("course_id"), // Binds course foreign key
                        rs.getDate("dob").toString(), // Binds DOB
                        rs.getTimestamp("created_at").toString() // Binds timestamp
                    ); // Ends Student mapping
                    
                    // Binds joined course name column details to student model
                    s.setCourseName(rs.getString("course_name"));
                    
                    // appends model instance to result array
                    list.add(s);
                } // Ends cursor loop
            } // Auto-closes ResultSet cursor
        } // Auto-closes connection and statement
        
        // Returns the list of mapped student models
        return list;
    } // Ends getStudents method

    /**
     * 📊 GET TOTAL STUDENT COUNT (incorporates search filtering for correct pagination counts)
     */
    // Declares method to resolve database record counts for search sets, throwing SQLException
    public int getStudentCount(String search) throws SQLException {
        // Formulates baseline query to count rows
        String sql = "SELECT COUNT(*) FROM students s INNER JOIN courses c ON s.course_id = c.id ";
        
        // Evaluates if user filters are active
        boolean hasSearch = (search != null && !search.trim().isEmpty());
        
        // Appends query constraints if filters are active
        if (hasSearch) {
            
            // Filters row counts based on search criteria
            sql += "WHERE s.name LIKE ? OR c.name LIKE ? ";
        } // Ends if block

        // Opens JDBC resources safely utilizing try-with-resources statement
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles SQL command
            
            // Checks if search query parameters must be mapped
            if (hasSearch) {
                
                // Formulates standard SQL wildcard pattern
                String likePattern = "%" + search.trim() + "%";
                
                // Binds wildcard string to first search parameter placeholder
                pstmt.setString(1, likePattern);
                
                // Binds wildcard string to second search parameter placeholder
                pstmt.setString(2, likePattern);
            } // Ends parameters check
            
            // Runs query execution and initializes database cursor
            try (ResultSet rs = pstmt.executeQuery()) {
                
                // Checks if count row was retrieved
                if (rs.next()) {
                    
                    // Returns count result from first column
                    return rs.getInt(1);
                } // Ends if block
            } // Auto-closes ResultSet cursor
        } // Auto-closes connection and prepared statement
        
        // Returns 0 if select query returned empty data
        return 0;
    } // Ends getStudentCount method

    /**
     * 💾 UPDATE: EDIT EXISTING STUDENT
     */
    // Declares update method returning transaction success boolean, throwing SQLException
    public boolean updateStudent(Student s) throws SQLException {
        // Enforces email uniqueness globally, excluding the current editing student record
        if (isEmailExists(s.getEmail(), s.getId())) {
            
            // Halts transaction by throwing custom SQLException to block duplicates
            throw new SQLException("🚨 Duplicate Email Detected! Another student is already registered with this email.");
        } // Ends duplicate validate
        
        // Formulates parameterized SQL update statement
        String sql = "UPDATE students SET name = ?, email = ?, phone = ?, course_id = ?, dob = ? WHERE id = ?";
        
        // Opens a try-with-resources statement to auto-manage JDBC resource objects
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles SQL update command
            
            // Binds student name parameter to first placeholder position
            pstmt.setString(1, s.getName());
            
            // Binds student email parameter to second placeholder position
            pstmt.setString(2, s.getEmail());
            
            // Binds student phone parameter to third placeholder position
            pstmt.setString(3, s.getPhone());
            
            // Binds student course mapped ID to fourth placeholder position
            pstmt.setInt(4, s.getCourseId());
            
            // Converts DOB string to SQL Date object and binds it to fifth placeholder position
            pstmt.setDate(5, Date.valueOf(s.getDob()));
            
            // Binds student primary key ID to sixth parameter placeholder
            pstmt.setInt(6, s.getId());
            
            // Executes database edit statement, returning true if edit count exceeds 0
            return pstmt.executeUpdate() > 0;
        } // Auto-closes connection and statement
    } // Ends updateStudent method

    /**
     * 🗑️ DELETE: REMOVE A STUDENT
     */
    // Declares deletion method by primary key returning success boolean and throwing SQLException
    public boolean deleteStudent(int id) throws SQLException {
        // Formulates parameterized SQL delete statement
        String sql = "DELETE FROM students WHERE id = ?";
        
        // Opens a try-with-resources statement to manage resource objects lifecycle
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Compiles SQL deletion command
            
            // Binds student primary key ID parameter
            pstmt.setInt(1, id);
            
            // Executes delete statement, returning true if rows deleted exceeds 0
            return pstmt.executeUpdate() > 0;
        } // Auto-closes connection and statement
    } // Ends deleteStudent method

    /**
     * 📊 ANALYTICS: GET AVERAGE AGE OF STUDENTS
     */
    // Declares analytic method to compute average student age returning a double, throwing SQLException
    public double getAverageAge() throws SQLException {
        // Formulates query calculating average age using MySQL TIMESTAMPDIFF function
        String sql = "SELECT AVG(TIMESTAMPDIFF(YEAR, dob, CURDATE())) FROM students";
        
        // Opens a try-with-resources statement to manage JDBC objects lifecycle
        try (Connection conn = DbConnection.getConnection(); // Resolves connection
             PreparedStatement pstmt = conn.prepareStatement(sql); // Compiles SQL command
             ResultSet rs = pstmt.executeQuery()) { // Executes command and retrieves database cursor
            
            // Checks if count row was retrieved
            if (rs.next()) {
                
                // Returns calculated average value from first column
                return rs.getDouble(1);
            } // Ends if block
        } // Auto-closes resource objects
        
        // Returns 0.0 if calculation failed or returned empty rows
        return 0.0;
    } // Ends getAverageAge method

    /**
     * 📊 ANALYTICS: GET TOTAL STUDENT COUNT
     */
    // Declares parameterless count method as proxy to parameter search count method
    public int getStudentCount() throws SQLException {
        
        // Runs count query passing blank search string to retrieve total global records count
        return getStudentCount("");
    } // Ends getStudentCount method
} // Ends StudentDao class declaration
