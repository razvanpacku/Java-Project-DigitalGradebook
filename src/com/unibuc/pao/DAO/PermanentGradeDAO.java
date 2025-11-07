package com.unibuc.pao.DAO;

import com.unibuc.pao.*;

import java.sql.*;

public class PermanentGradeDAO {
    private static final PermanentGradeDAO instance = new PermanentGradeDAO();

    public static PermanentGrade getOldStudentGrade(Student student, Course course) {
        String sql = "SELECT * FROM PERMANENT_GRADE WHERE student_id = ? AND course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            stmt.setInt(2, course.getId());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new PermanentGrade(
                        rs.getInt("permanent_grade_id"),
                        student,
                        course,
                        rs.getInt("grade_value")
                );
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isGradePermanent(Student student, Course course) {
        String sql = "SELECT * FROM PERMANENT_GRADE WHERE student_id = ? AND course_id = ? FETCH FIRST 1 ROWS ONLY";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            stmt.setInt(2, course.getId());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static int getLastPermanentGradeID() {
        String sql = "SELECT MAX(PERMANENT_GRADE_ID) FROM PERMANENT_GRADE";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static boolean createPermanentGrade(Course course, Student student, int grade_value) {
        String sql = "INSERT INTO permanent_grade (permanent_grade_id, course_id, student_id, grade_value) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, getLastPermanentGradeID()+1);
            stmt.setInt(2, course.getId());
            stmt.setInt(3, student.getId());
            stmt.setInt(4, grade_value);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
