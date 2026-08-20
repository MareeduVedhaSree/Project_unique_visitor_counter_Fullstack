//package com.uniquevisitor.DTO;
//
//
//public class VisitorRequest {
//    private String visitorId;
//    private String ipAddress;
//    private String userAgent;
//    
//    // Getters and Setters
//    public String getVisitorId() { return visitorId; }
//    public void setVisitorId(String visitorId) { this.visitorId = visitorId; }
//    
//    public String getIpAddress() { return ipAddress; }
//    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
//    
//    public String getUserAgent() { return userAgent; }
//    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
//}


package com.uniquevisitor.dto;  // ✅ CORRECT - lowercase dto

public class VisitorRequest {
    private String visitorId;
    private String ipAddress;
    private String userAgent;
    
    public String getVisitorId() {
        return visitorId;
    }
    
    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
}