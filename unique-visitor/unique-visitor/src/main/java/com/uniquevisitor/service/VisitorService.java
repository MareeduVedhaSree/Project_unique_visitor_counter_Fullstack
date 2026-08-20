package com.uniquevisitor.service;


import com.uniquevisitor.entity.Visitor;
import com.uniquevisitor.repository.VisitorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VisitorService {
    
    @Autowired
    private VisitorRepository visitorRepository;
    
    private Set<String> uniqueVisitors = ConcurrentHashMap.newKeySet(); 
    
    private Set<String> currentSessionVisitors = new HashSet<>();
    
    private LocalDateTime windowStartTime = LocalDateTime.now();
    
    /**
     * Add a visitor - automatically de-duplicates using HashSet
     */
    public boolean addVisitor(String visitorId, String ipAddress, String userAgent) {
        String normalizedId = normalizeVisitorId(visitorId);
        
        if (uniqueVisitors.contains(normalizedId)) {
            updateExistingVisitor(normalizedId, ipAddress);
            return false; 
        }
        
        if (visitorRepository.existsByVisitorId(normalizedId)) {
            uniqueVisitors.add(normalizedId);
            updateExistingVisitor(normalizedId, ipAddress);
            return false;
        }
        
        Visitor visitor = new Visitor(normalizedId, ipAddress, userAgent);
        visitorRepository.save(visitor);
        
        uniqueVisitors.add(normalizedId);
        currentSessionVisitors.add(normalizedId);
        
        return true; 
    }
    
    /**
     * Update existing visitor (increment visit count, update time)
     */
    private void updateExistingVisitor(String visitorId, String ipAddress) {
        visitorRepository.findByVisitorId(visitorId).ifPresent(visitor -> {
            visitor.incrementVisitCount();
            visitor.setIpAddress(ipAddress);
            visitorRepository.save(visitor);
        });
    }
    
    /**
     * Get unique visitor count for current period
     */
    public long getUniqueVisitorCount() {
        return uniqueVisitors.size();
    }
    
    /**
     * Get unique visitor count from database for a specific period
     */
    public long getUniqueVisitorCount(LocalDateTime start, LocalDateTime end) {
        return visitorRepository.countUniqueVisitorsInPeriod(start, end);
    }
    
    /**
     * Check if a visitor was seen
     */
    public boolean isVisitorSeen(String visitorId) {
        String normalizedId = normalizeVisitorId(visitorId);
        // Check in HashSet first (fast)
        if (uniqueVisitors.contains(normalizedId)) {
            return true;
        }
        return visitorRepository.existsByVisitorId(normalizedId);
    }
    
    /**
     * Reset for new reporting window
     */
    public void resetWindow() {
        uniqueVisitors.clear();
        currentSessionVisitors.clear();
        windowStartTime = LocalDateTime.now();
    }
    
    /**
     * Get current session visitors count
     */
    public int getSessionVisitorCount() {
        return currentSessionVisitors.size();
    }
    
    /**
     * Normalize visitor ID - ensure good hash quality
     */
    private String normalizeVisitorId(String visitorId) {
        if (visitorId == null) return null;
        return visitorId.trim().toLowerCase();
    }
    
    /**
     * Get all unique visitor IDs (for debugging/analytics)
     */
    public Set<String> getAllUniqueVisitorIds() {
        return new HashSet<>(uniqueVisitors);
    }
    
    /**
     * Get window statistics
     */
    public WindowStats getWindowStats() {
        WindowStats stats = new WindowStats();
        stats.uniqueCount = uniqueVisitors.size();
        stats.sessionCount = currentSessionVisitors.size();
        stats.windowStartTime = windowStartTime;
        stats.windowDuration = java.time.Duration.between(windowStartTime, LocalDateTime.now());
        return stats;
    }
    
    public static class WindowStats {
        public long uniqueCount;
        public int sessionCount;
        public LocalDateTime windowStartTime;
        public java.time.Duration windowDuration;
		public Object windowActive;
		public Object totalVisits;
    }
}