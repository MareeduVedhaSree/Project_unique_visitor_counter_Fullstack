package com.uniquevisitor.repository;


import com.uniquevisitor.entity.Visitor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    
    // Find visitor by visitorId
    Optional<Visitor> findByVisitorId(String visitorId);
    
    // Check if visitor exists
    boolean existsByVisitorId(String visitorId);
    
    // Find visitors in a time period
    List<Visitor> findByFirstVisitTimeBetween(LocalDateTime start, LocalDateTime end);
    
    // Count unique visitors in a period
    @Query("SELECT COUNT(DISTINCT v.visitorId) FROM Visitor v WHERE v.firstVisitTime BETWEEN ?1 AND ?2")
    long countUniqueVisitorsInPeriod(LocalDateTime start, LocalDateTime end);
}