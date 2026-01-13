package com.cyboard.app;

public class Tag {
    private Long id;
    private String name;
    private String description;
    private int usageCount;
    private boolean isSelected;
    private boolean isPreferred;
    
    public Tag() {
        // Default constructor
    }
    
    public Tag(Long id, String name, String description, int usageCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.usageCount = usageCount;
        this.isSelected = false;
        this.isPreferred = false;
    }
    
    public Tag(Long id, String name, String description, int usageCount, boolean isSelected, boolean isPreferred) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.usageCount = usageCount;
        this.isSelected = isSelected;
        this.isPreferred = isPreferred;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    public void setSelected(boolean selected) {
        isSelected = selected;
    }
    
    public boolean isPreferred() {
        return isPreferred;
    }
    
    public void setPreferred(boolean preferred) {
        isPreferred = preferred;
    }
}
