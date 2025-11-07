package com.unibuc.pao.DAO;

import com.unibuc.pao.Course;
import com.unibuc.pao.DatabaseConnection;
import com.unibuc.pao.Group;
import com.unibuc.pao.Teacher;

import java.sql.*;
import java.util.Vector;

public class GroupDAO {
    private static final GroupDAO instance = new GroupDAO();

    public static Group getGroupByID(int id){
        String sql = "select * from app_group where group_id=?";
        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                return new Group(
                        id,
                        rs.getInt("year"),
                        rs.getInt("group_nr")
                );
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }
    public static Group getGroupByNum(int num){
        int year = num/100;
        int groupNr = num%100;
        String sql = "select * from app_group where year = ? and group_nr = ?";
        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, year);
            stmt.setInt(2, groupNr);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                return new Group(
                        rs.getInt("group_id"),
                        rs.getInt("year"),
                        rs.getInt("group_nr")
                );
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }
    public static Vector<Group> getGroupsTeacherCourse(Teacher teacher, Course course, boolean assigned) {
        Vector<Group> groups = new Vector<>();
        String sql;

        if (assigned) {
            /// Get groups assigned to a certain teacher and course pair
            sql = "select g.*\n" +
                    "from app_group g, assigned_course ac\n" +
                    "where g.group_id = ac.group_id\n" +
                    "and ac.teacher_id = ? and ac.course_id = ?";
        } else {
            /// Get courses NOT assigned to the teacher but have at least one corresponding groupCourse
            sql = "select g.*\n" +
                    "from app_group g\n" +
                    "where not exists(\n" +
                    "    select 1\n" +
                    "    from assigned_course ac\n" +
                    "    where ac.course_id = ?\n" +
                    "    and ac.group_id = g.group_id\n" +
                    ")\n" +
                    "and exists(\n" +
                    "    select 1\n" +
                    "    from group_course gc\n" +
                    "    where gc.course_id = ?\n" +
                    "    and gc.group_id = g.group_id\n" +
                    ")";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if(assigned){
                stmt.setInt(1, teacher.getId());
                stmt.setInt(2, course.getId());
            }
            else{
                stmt.setInt(1, course.getId());
                stmt.setInt(2, course.getId());
            }
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Group group = new Group(
                        rs.getInt("group_id"),
                        rs.getInt("year"),
                        rs.getInt("group_nr")
                );
                groups.add(group);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return groups;
    }
}
