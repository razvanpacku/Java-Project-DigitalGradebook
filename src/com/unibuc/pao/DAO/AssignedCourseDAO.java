package com.unibuc.pao.DAO;

import com.unibuc.pao.*;

import java.sql.*;
import java.util.Optional;

public class AssignedCourseDAO {
    private static final AssignedCourseDAO instance = new AssignedCourseDAO();

    public static AssignedCourse getAssignedCourse(Group group, Course course) {
        String sql = "SELECT * FROM assigned_course WHERE GROUP_ID = ? and COURSE_ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            stmt.setInt(2, course.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Optional<User> userOption = UserDAO.getUserById(rs.getInt("teacher_id"));
                Teacher teacher = null;
                if (userOption.isPresent()) {
                    teacher = (Teacher) userOption.get();
                }
                String info = rs.getString("course_info");
                if(info == null){
                    info = "";
                }
                return new AssignedCourse(
                        group,
                        course,
                        teacher,
                        info

                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public static AssignedCourse getAssignedCourse(Group group, Course course, Teacher teacher) {
        String sql = "SELECT * FROM assigned_course WHERE GROUP_ID = ? and COURSE_ID = ? and TEACHER_ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            stmt.setInt(2, course.getId());
            stmt.setInt(3, teacher.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String info = rs.getString("course_info");
                if(info == null){
                    info = "";
                }
                return new AssignedCourse(
                        group,
                        course,
                        teacher,
                        info

                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public static boolean updateAssignedCourse(AssignedCourse assignedCourse) {
        String sql = "UPDATE assigned_course SET course_info = ? WHERE COURSE_ID = ? and GROUP_ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, assignedCourse.getInfo());

            stmt.setInt(2, assignedCourse.getCourse().getId());
            stmt.setInt(3, assignedCourse.getGroup().getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static boolean createAssignedCourse(AssignedCourse assignedCourse) {
        String sql = "INSERT INTO assigned_course (group_id, COURSE_ID, teacher_id, course_info) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, assignedCourse.getGroup().getId());
            stmt.setInt(2, assignedCourse.getCourse().getId());
            stmt.setInt(3, assignedCourse.getTeacher().getId());
            stmt.setString(4, assignedCourse.getInfo());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean removeAssignedCourse(AssignedCourse assignedCourse) {
        String sql = "DELETE FROM assigned_course WHERE group_id = ? and course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, assignedCourse.getGroup().getId());
            stmt.setInt(2, assignedCourse.getCourse().getId());
            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
