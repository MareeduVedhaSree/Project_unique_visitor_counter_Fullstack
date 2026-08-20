//
//
//package com.uniquevisitor.controller;
//import com.uniquevisitor.dto.VisitorRequest;
//import com.uniquevisitor.service.VisitorService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.format.annotation.DateTimeFormat;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Set;
//
//@RestController
//@RequestMapping("/api/visitors")
//public class VisitorController {
//    
//    @Autowired
//    private VisitorService visitorService;
//    
//    @PostMapping("/track")
//    public ResponseEntity<Map<String, Object>> trackVisitor(@RequestBody VisitorRequest request) {
//        boolean isNew = visitorService.addVisitor(
//            request.getVisitorId(),
//            request.getIpAddress(),
//            request.getUserAgent()
//        );
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("visitorId", request.getVisitorId());
//        response.put("isNewVisitor", isNew);
//        response.put("totalUniqueVisitors", visitorService.getUniqueVisitorCount());
//        response.put("message", isNew ? "Welcome new visitor!" : "Welcome back!");
//        response.put("timestamp", LocalDateTime.now());
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    @GetMapping("/count")
//    public ResponseEntity<Map<String, Object>> getUniqueCount() {
//        Map<String, Object> response = new HashMap<>();
//        response.put("uniqueVisitorCount", visitorService.getUniqueVisitorCount());
//        response.put("windowStartTime", LocalDateTime.now());
//        return ResponseEntity.ok(response);
//    }
//    
//    // ✅ IMPORTANT: @PathVariable is HERE!
//    @GetMapping("/check/{visitorId}")
//    public ResponseEntity<Map<String, Object>> checkVisitor(@PathVariable String visitorId) {
//        boolean exists = visitorService.isVisitorSeen(visitorId);
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("success", true);
//        response.put("visitorId", visitorId);
//        response.put("exists", exists);
//        response.put("message", exists ? "✅ Visitor was seen before" : "❌ Visitor not seen");
//        response.put("timestamp", LocalDateTime.now());
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    @PostMapping("/reset")
//    public ResponseEntity<Map<String, Object>> resetWindow() {
//        visitorService.resetWindow();
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("message", "Reporting window reset successfully");
//        response.put("timestamp", LocalDateTime.now());
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    @GetMapping("/all")
//    public ResponseEntity<Map<String, Object>> getAllVisitors() {
//        Set<String> visitors = visitorService.getAllUniqueVisitorIds();
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("success", true);
//        response.put("visitors", visitors);
//        response.put("count", visitors.size());
//        response.put("timestamp", LocalDateTime.now());
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    @GetMapping("/stats")
//    public ResponseEntity<Map<String, Object>> getStats() {
//        VisitorService.WindowStats stats = visitorService.getWindowStats();
//        
//        Map<String, Object> response = new HashMap<>();
//        response.put("success", true);
//        response.put("uniqueVisitors", stats.uniqueCount);
//        response.put("sessionVisitors", stats.sessionCount);
//        response.put("windowStartTime", stats.windowStartTime);
//        response.put("windowDuration", stats.windowDuration.toSeconds() + " seconds");
//        response.put("windowActive", stats.windowActive);
//        response.put("totalVisits", stats.totalVisits);
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    @GetMapping("/health")
//    public ResponseEntity<Map<String, Object>> healthCheck() {
//        Map<String, Object> response = new HashMap<>();
//        response.put("status", "UP");
//        response.put("service", "Unique Visitor Counter");
//        response.put("timestamp", LocalDateTime.now());
//        return ResponseEntity.ok(response);
//    }
//}











package com.uniquevisitor.controller;

import com.uniquevisitor.dto.VisitorRequest;
import com.uniquevisitor.service.VisitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/visitors")
@CrossOrigin(origins = "*")  // ✅ CORS ENABLED!
public class VisitorController {
    
    @Autowired
    private VisitorService visitorService;
    
    @PostMapping("/track")
    public ResponseEntity<Map<String, Object>> trackVisitor(@RequestBody VisitorRequest request) {
        boolean isNew = visitorService.addVisitor(
            request.getVisitorId(),
            request.getIpAddress(),
            request.getUserAgent()
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("visitorId", request.getVisitorId());
        response.put("isNewVisitor", isNew);
        response.put("totalUniqueVisitors", visitorService.getUniqueVisitorCount());
        response.put("message", isNew ? "🎉 Welcome new visitor!" : "👋 Welcome back!");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getUniqueCount() {
        Map<String, Object> response = new HashMap<>();
        response.put("uniqueVisitorCount", visitorService.getUniqueVisitorCount());
        response.put("windowStartTime", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check/{visitorId}")
    public ResponseEntity<Map<String, Object>> checkVisitor(@PathVariable("visitorId") String visitorId) {
        boolean exists = visitorService.isVisitorSeen(visitorId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("visitorId", visitorId);
        response.put("exists", exists);
        response.put("message", exists ? "✅ Visitor was seen before" : "❌ Visitor not seen");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetWindow() {
        visitorService.resetWindow();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Reporting window reset successfully");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllVisitors() {
        Set<String> visitors = visitorService.getAllUniqueVisitorIds();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("visitors", visitors);
        response.put("count", visitors.size());
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        VisitorService.WindowStats stats = visitorService.getWindowStats();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("uniqueVisitors", stats.uniqueCount);
        response.put("sessionVisitors", stats.sessionCount);
        response.put("windowStartTime", stats.windowStartTime);
        response.put("windowDuration", stats.windowDuration.toSeconds() + " seconds");
        response.put("windowActive", stats.windowActive);
        response.put("totalVisits", stats.totalVisits);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Unique Visitor Counter");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}