package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/admin-quizzes")
public class AdminQuizController {
    @Autowired
    private AdminQuizService quizService;

    @GetMapping
    public List<Quiz> getAllQuizzes() {
        return quizService.getAllQuizzes();
    }

    @PostMapping
    public ResponseEntity<?> createQuiz(@RequestBody Quiz quiz) {
    	System.out.println("Received Quiz Data: " + quiz);

    	if (quiz.getTitle() == null || quiz.getTitle().trim().isEmpty() ||
    	        quiz.getQuizLink() == null || quiz.getQuizLink().trim().isEmpty()) {
    	        return ResponseEntity.badRequest().body("Title and quizLink must not be null");
    	}
    	quizService.createQuiz(quiz);
    	return ResponseEntity.ok().build();

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok().build();
    }

}

@Service
class AdminQuizService {
	 @Autowired
	 private AdminQuizRepository quizRepository;

	 public List<Quiz> getAllQuizzes() {
		 return quizRepository.findAll();
	 }

	 public Quiz createQuiz(Quiz quiz) {
	    return quizRepository.save(quiz);
	 }

	 public void deleteQuiz(Long id) {
	    quizRepository.deleteById(id);
	 }
}

@Repository
interface AdminQuizRepository extends JpaRepository<Quiz, Long> {
}