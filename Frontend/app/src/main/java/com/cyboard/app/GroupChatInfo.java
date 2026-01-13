package com.cyboard.app;

/**
 * Model class for group chat information
 */
public class GroupChatInfo {
    private String groupId;
    private boolean isPrivate;
    private boolean isCreator;
    
    public GroupChatInfo(String groupId, boolean isPrivate, boolean isCreator) {
        this.groupId = groupId;
        this.isPrivate = isPrivate;
        this.isCreator = isCreator;
    }
    
    public String getGroupId() {
        return groupId;
    }
    
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }
    
    public boolean isPrivate() {
        return isPrivate;
    }
    
    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }
    
    public boolean isCreator() {
        return isCreator;
    }
    
    public void setCreator(boolean creator) {
        isCreator = creator;
    }
    
    public String getDisplayName() {
        if (isPrivate) {
            // Remove "private_username_" prefix for display
            String display = groupId;
            if (display.startsWith("private_")) {
                int lastUnderscore = display.lastIndexOf("_");
                if (lastUnderscore > 0) {
                    display = display.substring(lastUnderscore + 1).replace("_", " ");
                }
            }
            return display;
        }
        return groupId;
    }
}

