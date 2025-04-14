package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private TestRepository testRepository;

    @PostConstruct
    public void init() {
        // Create a test entry on application startup
        testRepository.save(new TestEntity("Database Test Entry"));
    }

    @GetMapping
    public ResponseEntity<?> testConnection() {
        try {
            List<TestEntity> data = testRepository.findAll();
            return ResponseEntity.ok("Database connected successfully! Found " + data.size() + " records.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                "Database connection failed: " + e.getMessage()
            );
        }
    }
}

@Entity
class TestEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;

    // Constructors, getters, setters
    public TestEntity() {}
    
    public TestEntity(String name) {
        this.name = name;
    }
    
    // Getters/Setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}

// 2. Repository Interface
@Repository
interface TestRepository extends JpaRepository<TestEntity, Long> {
}