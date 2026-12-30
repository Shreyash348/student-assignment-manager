package com.example.studentassignmentmanager;

import java.util.HashMap;
import java.util.Map;

public class Note {
    private String id; // Changed to String for Firebase compatibility
    private String title;
    private String content;
    private String category;
    private String imagePath;
    private String voicePath;
    private String filePath;
    private String timestamp;
    private String userId; // To track who uploaded the note
    private String userName;

    public Note() {}

    public Note(String id, String title, String content, String category, String imagePath, String voicePath, String filePath, String timestamp, String userId, String userName) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.imagePath = imagePath;
        this.voicePath = voicePath;
        this.filePath = filePath;
        this.timestamp = timestamp;
        this.userId = userId;
        this.userName = userName;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getVoicePath() { return voicePath; }
    public void setVoicePath(String voicePath) { this.voicePath = voicePath; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Map<String, Object> toMap() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("content", content);
        result.put("category", category);
        result.put("imagePath", imagePath);
        result.put("voicePath", voicePath);
        result.put("filePath", filePath);
        result.put("timestamp", timestamp);
        result.put("userId", userId);
        result.put("userName", userName);
        return result;
    }
}
