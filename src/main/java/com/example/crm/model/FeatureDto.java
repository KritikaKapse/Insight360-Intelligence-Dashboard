package com.example.crm.model;

public class FeatureDto {
    private String icon;
    private String title;
    private String description;

    public FeatureDto(String icon, String title, String description) {
        this.icon = icon;
        this.title = title;
        this.description = description;
    }

    // Getters (Thymeleaf needs these to display data)
    public String getIcon() { return icon; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }

    // Setters (Optional here but good practice)
    public void setIcon(String icon) { this.icon = icon; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
}