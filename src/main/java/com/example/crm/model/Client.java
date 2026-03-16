package com.example.crm.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String email;
    private String company;
    private String phone; // Zaroori: Calling ke liye phone number
    private String status = "Active";

    // --- NEW FIELDS FOR CALLING MANAGEMENT ---
    private LocalDate nextFollowUpDate; // Agali call kab karni hai?
    
    @Column(length = 1000) 
    private String lastCallNote; // Call ke baad ki history/notes

    private String priority; // High, Medium, Low (Hospitals ke liye zaroori)

    // Default Constructor
    public Client() {}

    // Updated Constructor
    public Client(String fullName, String email, String company, String phone, String status) {
        this.fullName = fullName;
        this.email = email;
        this.company = company;
        this.phone = phone;
        this.status = status;
    }

    // --- GETTERS AND SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getNextFollowUpDate() { return nextFollowUpDate; }
    public void setNextFollowUpDate(LocalDate nextFollowUpDate) { this.nextFollowUpDate = nextFollowUpDate; }

    public String getLastCallNote() { return lastCallNote; }
    public void setLastCallNote(String lastCallNote) { this.lastCallNote = lastCallNote; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}