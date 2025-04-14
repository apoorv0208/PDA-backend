package com.example.demo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin-contests")
public class AdminContestController {
    
    @Autowired
    private ContestService contestService;
    
    // Get all contests
    @GetMapping
    public ResponseEntity<List<Contest>> getAllContests() {
        List<Contest> contests = contestService.getAllContests();
        return new ResponseEntity<>(contests, HttpStatus.OK);
    }
    
    // Create a new contest
    @PostMapping
    public ResponseEntity<Contest> createContest(@RequestBody Contest contest) {
        Contest newContest = contestService.createContest(contest);
        return new ResponseEntity<>(newContest, HttpStatus.CREATED);
    }
    
    
    // Delete a contest
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteContest(@PathVariable("id") Long id) {
        contestService.deleteContest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}




@Service
class ContestService {
    
    @Autowired
    private ContestRepository contestRepository;
    
    public List<Contest> getAllContests() {
        return contestRepository.findAll();
    }
    
    @Autowired
    public ContestService(ContestRepository contestRepository) {
        this.contestRepository = contestRepository;
    }
    
    public Contest createContest(Contest contest) {
        return contestRepository.save(contest);
    }
    
    public void deleteContest(Long id) {
        contestRepository.deleteById(id);
    }
}