package com.example.anchor;

public class Item {

    private String id;
    private String ownerEmail;
    private String imageUri;
    private String name;
    private String category;
    private String description;
    private int grade;
    private String condition;
    private String school;
    private String emoji;

    // Constructor القديم للحفاظ على توافق أي كود سابق
    public Item(String name, String category, String description,
                int grade, String condition, String school, String emoji) {
        this("", "", "", name, category, description,
                grade, condition, school, emoji);
    }

    // Constructor الجديد للمنتجات المحفوظة
    public Item(String id, String ownerEmail, String imageUri,
                String name, String category, String description,
                int grade, String condition, String school, String emoji) {
        this.id = id == null ? "" : id;
        this.ownerEmail = ownerEmail == null ? "" : ownerEmail;
        this.imageUri = imageUri == null ? "" : imageUri;
        this.name = name == null ? "" : name;
        this.category = category == null ? "" : category;
        this.description = description == null ? "" : description;
        this.grade = grade;
        this.condition = condition == null ? "" : condition;
        this.school = school == null ? "" : school;
        this.emoji = emoji == null ? "📦" : emoji;
    }

    public String getId() { return id; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getImageUri() { return imageUri; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getGrade() { return grade; }
    public String getCondition() { return condition; }
    public String getSchool() { return school; }
    public String getEmoji() { return emoji; }

    public void setId(String id) { this.id = id; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setGrade(int grade) { this.grade = grade; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setSchool(String school) { this.school = school; }
    public void setEmoji(String emoji) { this.emoji = emoji; }
}