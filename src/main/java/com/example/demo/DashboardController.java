package com.example.demo;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



interface Contestcount extends JpaRepository<Contest, Long> {
    long count();
}

interface Quizcount extends JpaRepository<Quiz, Long> {
    long count();
}

interface Resourcecount extends JpaRepository<Resource, Long> {
    long count();
}

interface Announcementcount extends JpaRepository<Announcement, Long> {
    long count();
}

interface Reportcount extends JpaRepository<Reports, Integer> {
    long count();
}

@Service
class DashboardService {
    @Autowired
    private Contestcount contestRepository;
    
    @Autowired
    private Quizcount quizRepository;
    
    @Autowired
    private Resourcecount resourceRepository;
    
    @Autowired
    private Announcementcount announcementRepository;
    
    @Autowired
    private Reportcount reportRepository;
    
    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("contests", contestRepository.count());
        stats.put("totalQuizzes", quizRepository.count());
        stats.put("totalResources", resourceRepository.count());
        stats.put("totalAnnouncements", announcementRepository.count());
        stats.put("totalReports", reportRepository.count());

        
        // We don't add guidance since it doesn't exist as an entity
        return stats;
    }
}

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }
}
