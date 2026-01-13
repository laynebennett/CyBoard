package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tag_metadata")
public class CyTagMetadata {

    @Id
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @MapsId
    @JsonIgnore
    private CyTags tag;

    private Long usageCount = 0L;
    private LocalDateTime createdAt;
    private LocalDateTime lastUsedAt;
    private Boolean isTrending = false;
    private String category;

    public CyTagMetadata() {}

    public CyTagMetadata(CyTags tag) {
        this.tag = tag;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CyTags getTag() { return tag; }
    public void setTag(CyTags tag) { this.tag = tag; }

    public Long getUsageCount() { return usageCount; }
    public void setUsageCount(Long usageCount) { this.usageCount = usageCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastUsedAt() { return lastUsedAt; }
    public void setLastUsedAt(LocalDateTime lastUsedAt) { this.lastUsedAt = lastUsedAt; }

    public Boolean getIsTrending() { return isTrending; }
    public void setIsTrending(Boolean isTrending) { this.isTrending = isTrending; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return "CyTagMetadata{" +
                "id=" + id +
                ", usageCount=" + usageCount +
                ", isTrending=" + isTrending +
                ", category='" + category + '\'' +
                '}';
    }
}
