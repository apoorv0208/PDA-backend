package com.example.demo;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.transaction.Transactional;

@Entity
@Table(name = "visit_counter")
public class VisitCount {
 @Id
 private String id;
 private Long count;

 public VisitCount() {
 }

 public VisitCount(String id, Long count) {
     this.id = id;
     this.count = count;
 }

 public String getId() {
     return id;
 }

 public void setId(String id) {
     this.id = id;
 }

 public Long getCount() {
     return count;
 }

 public void setCount(Long count) {
     this.count = count;
 }
}

@Repository
interface VisitCountRepository extends JpaRepository<VisitCount, String> {
}

@Service
class VisitCountService {
 private final VisitCountRepository visitCountRepository;
 private static final String COUNTER_ID = "pda_website_visits";

 @Autowired
 public VisitCountService(VisitCountRepository visitCountRepository) {
     this.visitCountRepository = visitCountRepository;
     initializeCounter();
 }

 private void initializeCounter() {
     if (!visitCountRepository.existsById(COUNTER_ID)) {
         visitCountRepository.save(new VisitCount(COUNTER_ID, 0L));
     }
 }

 @Transactional
 public Long incrementAndGetVisitCount() {
     VisitCount counter = visitCountRepository.findById(COUNTER_ID)
             .orElse(new VisitCount(COUNTER_ID, 0L));
     counter.setCount(counter.getCount() + 1);
     visitCountRepository.save(counter);
     return counter.getCount();
 }

 public Long getVisitCount() {
     return visitCountRepository.findById(COUNTER_ID)
             .map(VisitCount::getCount)
             .orElse(0L);
 }
}

@RestController
@RequestMapping("/api/visits")
class VisitCountController {
 private final VisitCountService visitCountService;

 @Autowired
 public VisitCountController(VisitCountService visitCountService) {
     this.visitCountService = visitCountService;
 }

 @GetMapping("/count")
 public Map<String, Long> getVisitCount() {
     Map<String, Long> response = new HashMap<>();
     response.put("count", visitCountService.getVisitCount());
     return response;
 }

 @PostMapping("/increment")
 public Map<String, Long> incrementVisitCount() {
     Map<String, Long> response = new HashMap<>();
     response.put("count", visitCountService.incrementAndGetVisitCount());
     return response;
 }
}
