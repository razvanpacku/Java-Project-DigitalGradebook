package com.unibuc.pao.DAO;

import com.unibuc.pao.*;
import java.sql.*;
import java.util.Optional;

public class GroupCourseDAO {
    private static final GroupCourseDAO instance = new GroupCourseDAO();

    public static GroupCourse getGroupCourseById(int groupCourseId) {
        String sql = "SELECT * FROM group_course WHERE group_course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, groupCourseId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("group_course_id");
                int groupId = rs.getInt("group_id");
                int courseId = rs.getInt("course_id");

                Group group = GroupDAO.getGroupByID(groupId);
                Course course = CourseDAO.getCourseById(courseId);

                if (group != null && course != null) {
                    return new GroupCourse(id, group, course);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static Optional<GroupCourse> getGroupCourseByIdOptional(int groupCourseId) {
        GroupCourse groupCourse = getGroupCourseById(groupCourseId);
        return Optional.ofNullable(groupCourse);
    }

    public static GroupCourse getGroupCourse(Group group, Course course) {
        String sql = "SELECT * FROM group_course WHERE GROUP_ID = ? and COURSE_ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            stmt.setInt(2, course.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("group_course_id");

                    return new GroupCourse(id, group, course);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static boolean createGroupCourse(Group group, Course course) {
        String sql = "INSERT INTO group_course (group_course_id, group_id, course_id) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, getLastGroupCourseID()+1);
            stmt.setInt(2, group.getId());
            stmt.setInt(3, course.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int getLastGroupCourseID() {
        String sql = "SELECT MAX(group_course_id) FROM group_course";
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
    public static boolean removeGroupCourse(int groupCourseId) {
        String sql = "DELETE FROM group_course WHERE group_course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, groupCourseId);
            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean removeGroupCourse(GroupCourse groupCourse) {
        return removeGroupCourse(groupCourse.getId());
    }

    public static boolean removeGroupCourse(Group group, Course course) {
        String sql = "DELETE FROM group_course WHERE group_id = ? AND course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            stmt.setInt(2, course.getId());
            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean groupCourseExists(Group group, Course course) {
        String sql = "SELECT COUNT(*) FROM group_course WHERE group_id = ? AND course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            stmt.setInt(2, course.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}