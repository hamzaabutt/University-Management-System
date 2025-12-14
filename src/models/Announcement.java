package models;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Announcement Model Class
 * Represents the announcement table
 */
public class Announcement {
    private int announcementId;
    private String title;
    private String content;
    private String announcementType; // "General", "Academic", "Event"
    private String targetAudience; // "Students", "Employees", "All"
    private int batchYear;
    private int deptId;
    private int postedBy;
    private Timestamp postDate;
    private Date expiryDate;
    private boolean isActive;

    // Additional fields for joined data
    private String postedByName;
    private String deptName;

    // Constructors
    public Announcement() {
    }

    public Announcement(int announcementId, String title, String content, String announcementType,
            String targetAudience, int batchYear, int deptId, int postedBy,
            Timestamp postDate, Date expiryDate, boolean isActive) {
        this.announcementId = announcementId;
        this.title = title;
        this.content = content;
        this.announcementType = announcementType;
        this.targetAudience = targetAudience;
        this.batchYear = batchYear;
        this.deptId = deptId;
        this.postedBy = postedBy;
        this.postDate = postDate;
        this.expiryDate = expiryDate;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(int announcementId) {
        this.announcementId = announcementId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAnnouncementType() {
        return announcementType;
    }

    public void setAnnouncementType(String announcementType) {
        this.announcementType = announcementType;
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public int getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(int batchYear) {
        this.batchYear = batchYear;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public int getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(int postedBy) {
        this.postedBy = postedBy;
    }

    public Timestamp getPostDate() {
        return postDate;
    }

    public void setPostDate(Timestamp postDate) {
        this.postDate = postDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getPostedByName() {
        return postedByName;
    }

    public void setPostedByName(String postedByName) {
        this.postedByName = postedByName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    @Override
    public String toString() {
        return "Announcement{title='" + title + "', type=" + announcementType + ", active=" + isActive + "}";
    }
}
