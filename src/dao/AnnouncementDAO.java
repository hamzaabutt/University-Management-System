package dao;

import models.Announcement;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Announcement Data Access Object
 * Handles all database operations related to announcements
 */
public class AnnouncementDAO {
    private Connection connection;

    public AnnouncementDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Create a new announcement
     */
    public boolean createAnnouncement(String title, String content, String announcementType,
            String targetAudience, int batchYear, int deptId,
            int postedBy, Date expiryDate) {
        String query = "INSERT INTO announcement (Title, Content, AnnouncementType, TargetAudience, " +
                "BatchYear, DeptID, PostedBy, ExpiryDate, IsActive) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.setString(2, content);
            stmt.setString(3, announcementType);
            stmt.setString(4, targetAudience);
            if (batchYear > 0) {
                stmt.setInt(5, batchYear);
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            if (deptId > 0) {
                stmt.setInt(6, deptId);
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            stmt.setInt(7, postedBy);
            stmt.setDate(8, expiryDate);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get active announcements
     */
    public List<Announcement> getActiveAnnouncements() {
        List<Announcement> announcements = new ArrayList<>();
        String query = "SELECT a.*, e.FirstName, e.LastName " +
                "FROM announcement a " +
                "JOIN employee_personal_data e ON a.PostedBy = e.empID " +
                "WHERE a.IsActive = 1 AND (a.ExpiryDate IS NULL OR a.ExpiryDate >= CURDATE()) " +
                "ORDER BY a.PostDate DESC";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Announcement announcement = extractAnnouncementFromResultSet(rs);
                announcement.setPostedByName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                announcements.add(announcement);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return announcements;
    }

    /**
     * Get announcements by target audience
     */
    public List<Announcement> getAnnouncementsByAudience(String targetAudience, int deptId, int batchYear) {
        List<Announcement> announcements = new ArrayList<>();
        String query = "SELECT a.*, e.FirstName, e.LastName " +
                "FROM announcement a " +
                "JOIN employee_personal_data e ON a.PostedBy = e.empID " +
                "WHERE a.IsActive = 1 AND (a.ExpiryDate IS NULL OR a.ExpiryDate >= CURDATE()) " +
                "AND (a.TargetAudience = ? OR a.TargetAudience = 'All') " +
                "AND (a.DeptID IS NULL OR a.DeptID = ?) " +
                "AND (a.BatchYear IS NULL OR a.BatchYear = ?) " +
                "ORDER BY a.PostDate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, targetAudience);
            stmt.setInt(2, deptId);
            stmt.setInt(3, batchYear);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Announcement announcement = extractAnnouncementFromResultSet(rs);
                announcement.setPostedByName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                announcements.add(announcement);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return announcements;
    }

    /**
     * Get announcements by faculty
     */
    public List<Announcement> getAnnouncementsByFaculty(int empId) {
        List<Announcement> announcements = new ArrayList<>();
        String query = "SELECT a.*, e.FirstName, e.LastName " +
                "FROM announcement a " +
                "JOIN employee_personal_data e ON a.PostedBy = e.empID " +
                "WHERE a.PostedBy = ? " +
                "ORDER BY a.PostDate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Announcement announcement = extractAnnouncementFromResultSet(rs);
                announcement.setPostedByName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                announcements.add(announcement);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return announcements;
    }

    /**
     * Delete/deactivate announcement
     */
    public boolean deleteAnnouncement(int announcementId) {
        String query = "UPDATE announcement SET IsActive = 0 WHERE AnnouncementID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, announcementId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper method to extract Announcement object from ResultSet
     */
    private Announcement extractAnnouncementFromResultSet(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setAnnouncementId(rs.getInt("AnnouncementID"));
        announcement.setTitle(rs.getString("Title"));
        announcement.setContent(rs.getString("Content"));
        announcement.setAnnouncementType(rs.getString("AnnouncementType"));
        announcement.setTargetAudience(rs.getString("TargetAudience"));
        announcement.setBatchYear(rs.getInt("BatchYear"));
        announcement.setDeptId(rs.getInt("DeptID"));
        announcement.setPostedBy(rs.getInt("PostedBy"));
        announcement.setPostDate(rs.getTimestamp("PostDate"));
        announcement.setExpiryDate(rs.getDate("ExpiryDate"));
        announcement.setActive(rs.getBoolean("IsActive"));
        return announcement;
    }
}
