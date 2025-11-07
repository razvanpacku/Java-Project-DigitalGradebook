package com.unibuc.pao.DAO;

import com.unibuc.pao.Announcement;
import com.unibuc.pao.DatabaseConnection;
import com.unibuc.pao.User;

import java.sql.*;
import java.util.Optional;
import java.util.Vector;

public class AnnouncementDAO {
    private static final AnnouncementDAO instance = new AnnouncementDAO();

    public static int getLastAnnouncementID() {
        String sql = "SELECT MAX(ANNOUNCEMENT_ID) FROM announcement";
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

    public static Announcement createAnnouncement(String content, User author) {
        String sql = "INSERT INTO announcement(announcement_id, author_id, content, created) VALUES(?, ?, ?, ?)";
        Announcement announcement = new Announcement(getLastAnnouncementID()+1, content, author);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, announcement.getId());
            stmt.setInt(2, announcement.author().getId());
            stmt.setString(3, announcement.content());

            if (announcement.timestamp() != null) {
                stmt.setTimestamp(4, new Timestamp(announcement.timestamp().getTime()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0 ? announcement : null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Vector<Announcement> getAnnouncements() {
        String sql = "SELECT * FROM announcement";
        Vector<Announcement> announcements = new Vector<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Optional<User> authorOption = UserDAO.getUserById(rs.getInt("author_id"));
                if (authorOption.isPresent()) {
                    User author = authorOption.get();
                    Announcement announcement = new Announcement(
                            rs.getInt("announcement_id"),
                            rs.getString("content"),
                            author,
                            rs.getTime("created")
                    );
                    announcements.add(announcement);
                }

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return announcements;
    }
}
