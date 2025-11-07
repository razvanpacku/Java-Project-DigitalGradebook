package com.unibuc.pao.DAO;

import com.unibuc.pao.*;

import java.sql.*;
import java.util.Optional;
import java.util.Vector;

public class UserDAO {
    private static final UserDAO instance = new UserDAO();

    public static int getLastUserID(){
        String sql = "select max(user_id) from app_user";
        try(Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement()){
            ResultSet rs = stmt.executeQuery(sql);
            if(rs.next()){
                return rs.getInt(1);
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return -1;
    }

    public static Optional<User> getUserByEmail(String email) {
        String sql = "select * from app_user u where u.email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String roleString = rs.getString("user_role");
                Role role = Role.valueOf(roleString);
                int userId = rs.getInt("user_id");

                if (role == Role.STUDENT) {
                    String sql2 = "select * from student where user_id = ?";
                    try (PreparedStatement stmt2 = conn.prepareStatement(sql2)) {
                        stmt2.setInt(1, userId);
                        ResultSet rs2 = stmt2.executeQuery();
                        if (rs2.next()) {
                            Student student = new Student(
                                    userId,
                                    rs.getString("username"),
                                    email,
                                    rs.getString("user_password"),
                                    rs.getString("first_name"),
                                    rs.getString("last_name"),
                                    GroupDAO.getGroupByID(rs2.getInt("group_id")),
                                    rs2.getInt("join_year")
                            );
                            return Optional.of(student);
                        }
                    }
                }
                else if (role == Role.TEACHER) {
                    Teacher teacher = new Teacher(
                            userId,
                            rs.getString("username"),
                            email,
                            rs.getString("user_password"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    return Optional.of(teacher);
                }
                else if (role == Role.ADMIN) {
                    Admin admin = new Admin(
                            userId,
                            rs.getString("username"),
                            email,
                            rs.getString("user_password"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    return Optional.of(admin);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public static Optional<User> getUserById(int id) {
        String sql = "select * from app_user u where u.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String roleString = rs.getString("user_role");
                Role role = Role.valueOf(roleString);

                if (role == Role.STUDENT) {
                    String sql2 = "select * from student where user_id = ?";
                    try (PreparedStatement stmt2 = conn.prepareStatement(sql2)) {
                        stmt2.setInt(1, id);
                        ResultSet rs2 = stmt2.executeQuery();
                        if (rs2.next()) {
                            Student student = new Student(
                                    id,
                                    rs.getString("username"),
                                    rs.getString("email"),
                                    rs.getString("user_password"),
                                    rs.getString("first_name"),
                                    rs.getString("last_name"),
                                    GroupDAO.getGroupByID(rs2.getInt("group_id")),
                                    rs2.getInt("join_year")
                            );
                            return Optional.of(student);
                        }
                    }
                }
                else if (role == Role.TEACHER) {
                    Teacher teacher = new Teacher(
                            id,
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("user_password"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    return Optional.of(teacher);
                }
                else if (role == Role.ADMIN) {
                    Admin admin = new Admin(
                            id,
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("user_password"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    return Optional.of(admin);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public static boolean isEmailTaken(String email) {
        String sql = "SELECT COUNT(*) FROM app_user WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean isUsernameTaken(String username) {
        String sql = "SELECT COUNT(*) FROM app_user WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static int createUser(String email, String password, String firstName, String lastName, Role role, Group group, int joinYear) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            String userSql = "INSERT INTO app_user (user_id, username, email, user_password, first_name, last_name, user_role) VALUES (?, ?, ?, ?, ?, ?, ?)";
            int userId = getLastUserID() + 1;

            try (PreparedStatement userStmt = conn.prepareStatement(userSql)) {
                userStmt.setInt(1, userId);
                userStmt.setString(2, email);
                userStmt.setString(3, email);
                userStmt.setString(4, password);
                userStmt.setString(5, firstName);
                userStmt.setString(6, lastName);
                userStmt.setString(7, role.toString());

                userStmt.executeUpdate();
            }

            if (role == Role.STUDENT && group != null && joinYear != -1) {
                String studentSql = "INSERT INTO student (user_id, group_id, join_year) VALUES (?, ?, ?)";
                try (PreparedStatement studentStmt = conn.prepareStatement(studentSql)) {
                    studentStmt.setInt(1, userId);
                    studentStmt.setInt(2, group.getId());
                    studentStmt.setInt(3, joinYear);

                    studentStmt.executeUpdate();
                }
            }
            else if (role == Role.TEACHER) {
                String teacherSql = "INSERT INTO teacher {user_id} VALUES {?}";
                try (PreparedStatement teacherStmt = conn.prepareStatement(teacherSql)) {
                    teacherStmt.setInt(1, userId);

                    teacherStmt.executeUpdate();
                }
            }
            else if (role == Role.ADMIN) {
                String adminSql = "INSERT INTO admin (user_id) VALUES (?)";
                try (PreparedStatement adminStmt = conn.prepareStatement(adminSql)) {
                    adminStmt.setInt(1, userId);

                    adminStmt.executeUpdate();
                }
            }

            conn.commit();
            return userId;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static boolean updateUser(User user) {
        String sql = "UPDATE app_user SET username = ?, email = ?, user_password = ?, first_name = ?, last_name = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getLastName());
            stmt.setInt(6, user.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Vector<User> getStudentsGroup(Group group){
        String sql = "SELECT * FROM app_user u, student s WHERE u.user_id = s.user_id and group_id = ?";

        Vector<User> students = new Vector<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, group.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("user_password"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        GroupDAO.getGroupByID(rs.getInt("group_id")),
                        rs.getInt("join_year")
                ));
            }
            return students;

        } catch (SQLException e) {
            e.printStackTrace();
            return students;
        }
    }
}
