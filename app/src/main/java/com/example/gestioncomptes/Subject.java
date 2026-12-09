package com.example.gestioncomptes;

public class Subject {
    private int id;
    private String name;
    private String code;
    private String teacher;
    private String description;
    private int userId;
    private int isDeleted;
    private int colorIndex;

    public Subject(int id, String name, String code, String teacher, String description, int userId, int isDeleted) {
        this(id, name, code, teacher, description, userId, isDeleted, 0);
    }

    public Subject(
            int id,
            String name,
            String code,
            String teacher,
            String description,
            int userId,
            int isDeleted,
            int colorIndex
    ) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.teacher = teacher;
        this.description = description;
        this.userId = userId;
        this.isDeleted = isDeleted;
        this.colorIndex = colorIndex;
    }

    public Subject(int id, String name, String code, String teacher, String description, int userId) {
        this(id, name, code, teacher, description, userId, 0);
    }

    public Subject(String name, String code, String teacher, String description, int userId) {
        this(-1, name, code, teacher, description, userId, 0, -1);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getTeacher() { return teacher; }
    public String getDescription() { return description; }
    public int getUserId() { return userId; }
    public int getIsDeleted() { return isDeleted; }
    public int getColorIndex() { return colorIndex; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }
    public void setTeacher(String teacher) { this.teacher = teacher; }
    public void setDescription(String description) { this.description = description; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setIsDeleted(int isDeleted) { this.isDeleted = isDeleted; }
    public void setColorIndex(int colorIndex) { this.colorIndex = colorIndex; }
}
