package com.unibuc.pao.DAO;

import com.unibuc.pao.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class CourseDAO {
    private static final CourseDAO instance = new CourseDAO();

    public static Course getCourseById(int id){
        String sql = "select * from course where course_id = ?";
        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                return new Course(
                        id,
                        rs.getInt("year"),
                        rs.getString("title")
                );
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }
    public static Course getCourseByTitle(String title){
        String sql = "select * from course where title = ?";
        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, title);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                return new Course(
                        rs.getInt("course_id"),
                        rs.getInt("year"),
                        title
                );
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<Course> getCoursesGroup(Group group, boolean assigned) {
        Vector<Course> courses = new Vector<>();
        String sql;

        if (assigned) {
            /// Get courses assigned to the group
            sql = "SELECT c.* FROM course c, group_course gc " +
                    "WHERE c.course_id = gc.course_id AND gc.group_id = ?";
        } else {
            /// Get courses NOT assigned to the group but matching the year
            sql = "SELECT c.* FROM course c, app_group g " +
                    "WHERE c.year = g.year AND g.group_id = ? " +
                    "AND NOT EXISTS (SELECT 1 FROM group_course gc " +
                    "WHERE gc.course_id = c.course_id AND gc.group_id = g.group_id)";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Course course = new Course(
                        rs.getInt("course_id"),
                        rs.getInt("year"),
                        rs.getString("title")
                );
                courses.add(course);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    public static Vector<Course> getCoursesTeacher(Teacher teacher, boolean assigned) {
        Vector<Course> courses = new Vector<>();
        String sql;

        if (assigned) {
            /// Get courses assigned to the teacher
            sql = "SELECT c.* FROM course c, assigned_course ac " +
                    "WHERE c.course_id = ac.course_id AND ac.teacher_id = ?";
        } else {
            /// Get courses NOT assigned to the teacher but have at least one corresponding groupCourse
            sql = "select c.*\n" +
                    "from course c\n" +
                    "where not exists(\n" +
                    "    select 1\n" +
                    "    from assigned_course ac\n" +
                    "    where ac.teacher_id = ?\n" +
                    "    and ac.course_id = c.course_id\n" +
                    ")\n" +
                    "and exists(\n" +
                    "    select 1\n" +
                    "    from group_course gc\n" +
                    "    where gc.course_id = c.course_id\n" +
                    ")";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacher.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Course course = new Course(
                        rs.getInt("course_id"),
                        rs.getInt("year"),
                        rs.getString("title")
                );
                courses.add(course);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    public static Vector<Course> getPermentableGrades(Student student){
        Vector<Course> courses = new Vector<>();
        String sql= "select c.*\n" +
                "from course c, group_course gc, grade g\n" +
                "where c.course_id = gc.course_id and g.group_course_id = gc.group_course_id\n" +
                "and g.student_id = ?\n" +
                "and g.grade_value != -1\n" +
                "and not exists(\n" +
                "    select 1\n" +
                "    from permanent_grade pg\n" +
                "    where pg.student_id = g.student_id\n" +
                "    and pg.course_id = gc.course_id\n" +
                ")";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Course course = new Course(
                        rs.getInt("course_id"),
                        rs.getInt("year"),
                        rs.getString("title")
                );
                courses.add(course);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }
}
