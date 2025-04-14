package com.example.demo;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.*;

@Entity
@Table(name = "quizzes")
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String quiz_Link;
    
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	
	@Override
	public String toString() {
		return "Quiz [id=" + id + ", title=" + title + ", quizLink=" + quiz_Link + "]";
	}
	public String getQuizLink() {
		return quiz_Link;
	}
	public void setQuizLink(String quizLink) {
		this.quiz_Link = quizLink;
	}
}

interface QuizRepository extends JpaRepository<Quiz, Long> {
}

@RestController
@RequestMapping("/api/quizzes")
class QuizController {

    @Autowired
    private QuizRepository quizRepository;

    @GetMapping
    public ResponseEntity<List<Quiz>> getAllQuizzes() {
        System.out.println("################### Request to fetch all quizzes ###################");
        List<Quiz> quizzes = quizRepository.findAll();
        
        System.out.println("Fetched quizzes: " + quizzes); // Debugging line

        if (quizzes.isEmpty()) {
            System.out.println("No quizzes found in the database.");
        }

        return ResponseEntity.ok(quizzes);
    }

}