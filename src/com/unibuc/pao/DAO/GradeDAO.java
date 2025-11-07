package com.unibuc.pao.DAO;

import com.unibuc.pao.*;
import java.sql.*;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Vector;

public class GradeDAO {
    private static final GradeDAO instance = new GradeDAO();

    public static boolean createGrade(Grade grade) {
        String sql = "INSERT INTO grade (grade_id, group_course_id, student_id, grade_value, grade_time) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, grade.getId());
            stmt.setInt(2, grade.getGroupCourse().getId());
            stmt.setInt(3, grade.getStudent().getId());
            stmt.setInt(4, grade.getGrade());

            if (grade.getTime() != null) {
                stmt.setTimestamp(5, new Timestamp(grade.getTime().getTime()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static Grade createGrade(GroupCourse groupCourse, Student student) {
        int nextId = getLastGradeID() + 1;
        Grade grade = new Grade(nextId, groupCourse, student);
        if(createGrade(grade)) {
            return grade;
        }
        return null;
    }

    public static int getLastGradeID() {
        String sql = "SELECT MAX(grade_id) FROM grade";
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


    public static boolean updateGrade(Grade grade) {
        String sql = "UPDATE grade SET grade_value = ?, grade_time = ? WHERE grade_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, grade.getGrade());

            if (grade.getTime() != null) {
                stmt.setTimestamp(2, new Timestamp(grade.getTime().getTime()));
            } else {
                stmt.setNull(2, Types.TIMESTAMP);
            }

            stmt.setInt(3, grade.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Grade> getGradesByGroupCourse(int groupCourseId) {
        String sql = "SELECT * FROM grade WHERE group_course_id = ?";
        List<Grade> grades = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, groupCourseId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int gradeId = rs.getInt("grade_id");
                int studentId = rs.getInt("student_id");
                int gradeValue = rs.getInt("grade_value");
                Timestamp gradeTime = rs.getTimestamp("grade_time");

                // Load student and create grade object
                Optional<User> userOpt = UserDAO.getUserById(studentId);
                if (userOpt.isPresent() && userOpt.get() instanceof Student) {
                    Student student = (Student) userOpt.get();
                    GroupCourse groupCourse = GroupCourseDAO.getGroupCourseById(groupCourseId);

                    Grade grade = new Grade(gradeId, groupCourse, student);
                    if (gradeValue != -1) {
                        grade.setGrade(gradeValue);
                    }
                    grades.add(grade);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grades;
    }

    public static Grade getStudentGrade(Student student, Course course) {
        String sql = "select g.* from group_course gc, grade g where gc.group_id = ? and gc.course_id = ? and g.student_id = ? and g.group_course_id = gc.group_course_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getGroup().getId());
            stmt.setInt(2, course.getId());
            stmt.setInt(3, student.getId());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Grade(
                        rs.getInt("grade_id"),
                        GroupCourseDAO.getGroupCourseById(rs.getInt("group_course_id")),
                        student,
                        rs.getInt("grade_value"),
                        rs.getTime("grade_time")
                );
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
