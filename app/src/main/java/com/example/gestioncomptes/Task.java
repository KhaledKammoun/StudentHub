package com.example.gestioncomptes;

public class Task {
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";

    public static final String STATUS_TODO = "TODO";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";

    private int id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private String status;
    private int subjectId;
    private int userId;
    private int isDeleted;

    public Task(int id, String title, String description, String dueDate, String priority,
                String status, int subjectId, int userId, int isDeleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.subjectId = subjectId;
        this.userId = userId;
        this.isDeleted = isDeleted;
    }

    public Task(int id, String title, String description, String dueDate, String priority,
                String status, int subjectId, int userId) {
        this(id, title, description, dueDate, priority, status, subjectId, userId, 0);
    }

    public Task(String title, String description, String dueDate, String priority, String status,
                int subjectId, int userId) {
        this(-1, title, description, dueDate, priority, status, subjectId, userId, 0);
    }

    public Task(int id, String title, String description, int subjectId, int userId) {
        this(id, title, description, null, PRIORITY_MEDIUM, STATUS_TODO, subjectId, userId, 0);
    }

    public Task(String title, String description, int subjectId, int userId) {
        this(-1, title, description, subjectId, userId);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public int getUserId() {
        return userId;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }
}
