package com.example.crm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "behavioral_data")
public class BehavioralData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String userId;
    
    @Column(length = 500) // Action description thoda bada ho sakta hai
    private String action;
    
    private LocalDateTime timestamp;
    
    private String riskLevel; // e.g., Low, Medium, High, Critical

    // Automate Timestamp: Jab bhi naya record create hoga, current time apne aap set ho jayega
    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }

    // Default Constructor (Required by JPA)
    public BehavioralData() {}
    
    // Parameterized Constructor for easy use in Services/Controllers
    public BehavioralData(String userId, String action, String riskLevel) {
        this.userId = userId;
        this.action = action;
        this.riskLevel = riskLevel;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
}