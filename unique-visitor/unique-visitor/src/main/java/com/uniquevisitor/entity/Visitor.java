package com.uniquevisitor.entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "visitors")
public class Visitor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String visitorId;  // Normalized visitor ID
    
    @Column(nullable = false)
    private String ipAddress;
    
    private String userAgent;
    
    @Column(nullable = false)
    private LocalDateTime firstVisitTime;
    
    private LocalDateTime lastVisitTime;
    
    private int visitCount;
    
    // Constructors
    public Visitor() {}
    
    public Visitor(String visitorId, String ipAddress, String userAgent) {
        this.visitorId = visitorId;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.firstVisitTime = LocalDateTime.now();
        this.lastVisitTime = LocalDateTime.now();
        this.visitCount = 1;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getVisitorId() { return visitorId; }
    public void setVisitorId(String visitorId) { this.visitorId = visitorId; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public LocalDateTime getFirstVisitTime() { return firstVisitTime; }
    public void setFirstVisitTime(LocalDateTime firstVisitTime) { this.firstVisitTime = firstVisitTime; }
    
    public LocalDateTime getLastVisitTime() { return lastVisitTime; }
    public void setLastVisitTime(LocalDateTime lastVisitTime) { this.lastVisitTime = lastVisitTime; }
    
    public int getVisitCount() { return visitCount; }
    public void setVisitCount(int visitCount) { this.visitCount = visitCount; }
    
    public void incrementVisitCount() {
        this.visitCount++;
        this.lastVisitTime = LocalDateTime.now();
    }
    
    // equals and hashCode based on visitorId (IMPORTANT for HashSet)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Visitor visitor = (Visitor) o;
        return visitorId != null && visitorId.equals(visitor.visitorId);
    }
    
    @Override
    public int hashCode() {
        return visitorId != null ? visitorId.hashCode() : 0;
    }
}