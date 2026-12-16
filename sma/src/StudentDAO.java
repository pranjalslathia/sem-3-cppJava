import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for performing CRUD and search operations
 * on the students table using JDBC PreparedStatement.
 */
public class StudentDAO {

    /**
     * Inserts a new student record into the SQLite database.
     *
     * @param student Student object to save
     * @return true if the student was added successfully, false otherwise
     */
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (name, roll_number, email, phone, course, semester, gender) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setStudentParameters(pstmt, student);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all student records ordered by ID.
     *
     * @return list of all students
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, roll_number, email, phone, course, semester, gender "
                   + "FROM students ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Searches students by name, roll number, or course (case-insensitive).
     *
     * @param keyword search text
     * @return list of matching students
     */
    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, roll_number, email, phone, course, semester, gender "
                   + "FROM students "
                   + "WHERE LOWER(name) LIKE ? OR LOWER(roll_number) LIKE ? OR LOWER(course) LIKE ? "
                   + "ORDER BY id ASC";

        String pattern = "%" + keyword.toLowerCase() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRowToStudent(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Updates an existing student record in the database.
     *
     * @param student Student object with updated values and valid ID
     * @return true if the record was updated, false otherwise
     */
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students "
                   + "SET name = ?, roll_number = ?, email = ?, phone = ?, course = ?, semester = ?, gender = ? "
                   + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setStudentParameters(pstmt, student);
            pstmt.setInt(8, student.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a student record by ID.
     *
     * @param id student ID to delete
     * @return true if a record was deleted, false otherwise
     */
    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether a roll number already exists in the database.
     *
     * @param rollNumber roll number to check
     * @param excludeId  student ID to exclude (use -1 when adding a new student)
     * @return true if a duplicate roll number exists
     */
    public boolean isRollNumberExists(String rollNumber, int excludeId) {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(roll_number) = LOWER(?) AND id != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, rollNumber.trim());
            pstmt.setInt(2, excludeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking roll number: " + e.getMessage());
        }
        return false;
    }

    /**
     * Returns the total number of students stored in the database.
     *
     * @return total student count
     */
    public int getTotalStudentCount() {
        String sql = "SELECT COUNT(*) FROM students";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting students: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Binds common student fields to a PreparedStatement.
     */
    private void setStudentParameters(PreparedStatement pstmt, Student student) throws SQLException {
        pstmt.setString(1, student.getName());
        pstmt.setString(2, student.getRollNumber());
        pstmt.setString(3, student.getEmail());
        pstmt.setString(4, student.getPhone());
        pstmt.setString(5, student.getCourse());
        pstmt.setInt(6, student.getSemester());
        pstmt.setString(7, student.getGender());
    }

    /**
     * Maps a ResultSet row to a Student object.
     */
    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("roll_number"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("course"),
                rs.getInt("semester"),
                rs.getString("gender")
        );
    }
}
