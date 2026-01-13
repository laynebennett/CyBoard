package coms309.cyboard.app;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class CyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reportingUser;

    private String reportedUser;

    private String reason;

    private Long thePostId;

    @ManyToOne
    @JoinColumn(name = "post_id", insertable = false, updatable = false)
    private CyPost post;

    private LocalDateTime created_time;

    @PrePersist
    protected void onCreate() {
        this.created_time = LocalDateTime.now();
    }

    public CyReport() {}

    public CyReport(String reportingUser, String reportedUser, String reason, Long thePostId) {
        this.reportingUser = reportingUser;
        this.reportedUser = reportedUser;
        this.reason = reason;
        this.thePostId = thePostId;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getReportingUser() {
        return reportingUser;
    }
    public void setReportingUser(String reportingUser) {
        this.reportingUser = reportingUser;
    }
    public String getReportedUser() {
        return reportedUser;
    }
    public void setReportedUser(String reportedUser) {
        this.reportedUser = reportedUser;
    }
    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
    public Long getThePostId() {
        return thePostId;
    }
    public void setThePostId(Long thePostId) {
        this.thePostId = thePostId;
    }
    public CyPost getPost() {
        return post;
    }
    public void setPost(CyPost post) {
        this.post = post;
    }
    public void setCreatedTime(LocalDateTime createdTime) {
        this.created_time = createdTime;
    }
    public LocalDateTime getCreatedTime() {
        return created_time;
    }

}
