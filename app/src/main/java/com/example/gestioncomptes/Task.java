package com.example.gestioncomptes;

public class Task {
    private int id;
    private final String title;
    private final String description;
    private final int subjectId;
    private final int userId;

    public Task(int id, String title, String description, int subjectId, int userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subjectId = subjectId;
        this.userId = userId;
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

    public int getSubjectId() {
        return subjectId;
    }

    public int getUserId() {
        return userId;
    }
}
