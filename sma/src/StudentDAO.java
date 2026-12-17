import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class StudentDAO {

    public List<String> getAllCourses() {
        List<String> courses = new ArrayList<>();
        String sql = "SELECT course_name FROM courses ORDER BY course_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                courses.add(rs.getString("course_name"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching courses: " + e.getMessage());
        }
        return courses;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (name, roll_number, email, phone, course_id, semester, gender) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int courseId = getOrCreateCourseId(conn, student.getCourse());
            setStudentParameters(pstmt, student, courseId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.id, s.name, s.roll_number, s.email, s.phone, "
                   + "COALESCE(c.course_name, '') AS course_name, s.semester, s.gender "
                   + "FROM students s "
                   + "LEFT JOIN courses c ON s.course_id = c.course_id "
                   + "ORDER BY s.id ASC";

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

    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.id, s.name, s.roll_number, s.email, s.phone, "
                   + "COALESCE(c.course_name, '') AS course_name, s.semester, s.gender "
                   + "FROM students s "
                   + "LEFT JOIN courses c ON s.course_id = c.course_id "
                   + "WHERE LOWER(s.name) LIKE ? OR LOWER(s.roll_number) LIKE ? OR LOWER(c.course_name) LIKE ? "
                   + "ORDER BY s.id ASC";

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

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students "
                   + "SET name = ?, roll_number = ?, email = ?, phone = ?, course_id = ?, semester = ?, gender = ? "
                   + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int courseId = getOrCreateCourseId(conn, student.getCourse());
            setStudentParameters(pstmt, student, courseId);
            pstmt.setInt(8, student.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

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

    private int getOrCreateCourseId(Connection conn, String courseName) throws SQLException {
        String selectSQL = "SELECT course_id FROM courses WHERE course_name = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setString(1, courseName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("course_id");
                }
            }
        }

        String insertSQL = "INSERT INTO courses (course_name) VALUES (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, courseName);
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Unable to resolve course_id for: " + courseName);
    }

    private void setStudentParameters(PreparedStatement pstmt, Student student, int courseId) throws SQLException {
        pstmt.setString(1, student.getName());
        pstmt.setString(2, student.getRollNumber());
        pstmt.setString(3, student.getEmail());
        pstmt.setString(4, student.getPhone());
        pstmt.setInt(5, courseId);
        pstmt.setInt(6, student.getSemester());
        pstmt.setString(7, student.getGender());
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("roll_number"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("course_name"),
                rs.getInt("semester"),
                rs.getString("gender")
        );
    }
}
